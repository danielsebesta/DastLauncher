package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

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
import kotlinx.coroutines.flow.onEach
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

    // Noted on the same emission that carries the role, so a screen never sees "has been home" with a stale role.
    private var hasBeenHome = false

    val uiState: StateFlow<OnboardingUiState> = combine(
        homeRole.isHomeApp.onEach { hasBeenHome = hasBeenHome || it },
        preferences.isFinished,
        local,
    ) { isHomeApp, finished, local -> stateOf(isHomeApp, finished, local) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber),
            initialValue = OnboardingUiState.Loading,
        )

    init {
        // Rule 11: once the role has been held, losing it leads to settings rather than back to welcome.
        viewModelScope.launch {
            homeRole.isHomeApp.collect { isHomeApp ->
                local.update { it.copy(picking = it.picking && isHomeApp) }
            }
        }
    }

    fun onEvent(event: OnboardingEvent) {
        when (event) {
            // The host shows the system's screen; the answer arrives as HomeRoleRequestAnswered.
            OnboardingEvent.HomeRoleRequested -> Unit

            OnboardingEvent.HomeRoleRequestAnswered -> countAnswer()

            // Home is another activity; the host opens it.
            OnboardingEvent.LookAroundRequested -> Unit

            OnboardingEvent.PickFavouritesRequested -> local.update { it.copy(picking = true) }

            OnboardingEvent.PickerDismissed -> local.update { it.copy(picking = false) }

            OnboardingEvent.ReadyPassed -> markFinished()

            OnboardingEvent.RestoreRequested -> local.update { it.copy(restoring = true, restoreStopped = false) }

            OnboardingEvent.RestoreFinished -> markFinishedAfterRestore()

            OnboardingEvent.RestoreStopped -> local.update { it.copy(restoring = false, restoreStopped = true) }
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
        // The picker's "Done" finishes the first run as well, so Ready is not the only screen that can.
        if (uiState.value != OnboardingUiState.Ready && uiState.value != OnboardingUiState.Picker) return
        finishFirstRun()
    }

    /** Rule 7: a restored file ends the first run from either screen that offered the restore. */
    private fun markFinishedAfterRestore() {
        val screen = uiState.value
        if (screen !is OnboardingUiState.Welcome && screen != OnboardingUiState.Ready) return
        finishFirstRun()
    }

    private fun finishFirstRun() {
        viewModelScope.launch { preferences.markFinished() }
    }

    private fun stateOf(isHomeApp: Boolean, finished: Boolean, local: LocalState): OnboardingUiState = when {
        // Rule 8: becoming home by any path shows Ready once, whatever the user was doing before.
        isHomeApp && !finished && local.picking -> OnboardingUiState.Picker

        isHomeApp && !finished -> OnboardingUiState.Ready

        finished || hasBeenHome -> OnboardingUiState.Settings

        else -> OnboardingUiState.Welcome(
            roleWasDeclined = local.declines > 0,
            opensHomeSettings = local.declines >= DECLINES_BEFORE_SETTINGS,
            restoring = local.restoring,
            restoreStopped = local.restoreStopped,
        )
    }

    /** Only this start's progress: nothing here is worth keeping once the app is gone. */
    private data class LocalState(
        val declines: Int = 0,
        val picking: Boolean = false,
        val restoring: Boolean = false,
        val restoreStopped: Boolean = false,
    )
}

/** Rule 4: after two declined requests in a row the button opens the system's default-home-app screen. */
private const val DECLINES_BEFORE_SETTINGS = 2
