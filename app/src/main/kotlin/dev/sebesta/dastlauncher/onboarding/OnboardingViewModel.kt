package dev.sebesta.dastlauncher.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

private val StopSharingAfterLastSubscriber = 5.seconds

/**
 * The first run (rules 1 to 8) and the role it watches afterwards (rule 11).
 *
 * The screen follows the role rather than a step counter, so the role can be gained and lost behind the app's back,
 * in system settings for example, and the screen catches up on the next refresh.
 */
@HiltViewModel
class OnboardingViewModel @Inject internal constructor(
    private val homeRole: HomeRoleRepository,
    private val preferences: OnboardingPreferences,
) : ViewModel() {
    private val local = MutableStateFlow(LocalState())

    val uiState: StateFlow<OnboardingUiState> = combine(
        homeRole.isHomeApp,
        preferences.isFinished,
        local,
    ) { isHomeApp, finished, local -> stateOf(isHomeApp, finished, local) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber),
            initialValue = OnboardingUiState.Loading,
        )

    init {
        // Rule 11: once the role has been held, losing it leads to home with the card rather than back to welcome.
        viewModelScope.launch {
            homeRole.isHomeApp.collect { isHomeApp -> if (isHomeApp) local.update { it.copy(hasBeenHome = true) } }
        }
    }

    fun onEvent(event: OnboardingEvent) {
        when (event) {
            // The host shows the system's screen; the answer arrives as HomeRoleRequestAnswered.
            OnboardingEvent.HomeRoleRequested -> Unit

            OnboardingEvent.HomeRoleRequestAnswered -> countAnswer()

            OnboardingEvent.LookAroundRequested -> local.update { it.copy(lookAround = true) }

            OnboardingEvent.ReadyPassed -> markFinished()
        }
    }

    /** Rule 11: the role is read again on every start and resume, because apps cannot observe it. */
    fun refreshHomeRole() {
        homeRole.refresh()
    }

    private fun countAnswer() {
        viewModelScope.launch {
            homeRole.refresh()
            // A return without the role is a declined request, and two in a row change where the button leads.
            if (!homeRole.isHomeApp.first()) local.update { it.copy(declines = it.declines + 1) }
        }
    }

    private fun markFinished() {
        if (uiState.value != OnboardingUiState.Ready) return
        viewModelScope.launch { preferences.markFinished() }
    }

    private fun stateOf(isHomeApp: Boolean, finished: Boolean, local: LocalState): OnboardingUiState = when {
        // Rule 8: becoming home by any path shows Ready once, whatever the user was doing before.
        isHomeApp && !finished -> OnboardingUiState.Ready

        finished || local.lookAround || local.hasBeenHome -> OnboardingUiState.Home

        else -> OnboardingUiState.Welcome(
            roleWasDeclined = local.declines > 0,
            opensHomeSettings = local.declines >= DECLINES_BEFORE_SETTINGS,
        )
    }

    /** Only this start's progress: nothing here is worth keeping once the app is gone. */
    private data class LocalState(
        val declines: Int = 0,
        val lookAround: Boolean = false,
        val hasBeenHome: Boolean = false,
    )
}

/** Rule 4: after two declined requests in a row the button opens the system's default-home-app screen. */
private const val DECLINES_BEFORE_SETTINGS = 2
