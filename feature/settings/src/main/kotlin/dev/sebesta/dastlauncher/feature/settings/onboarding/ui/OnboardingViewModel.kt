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

@HiltViewModel
class OnboardingViewModel @Inject internal constructor(
    private val homeRole: HomeRoleRepository,
    private val preferences: OnboardingPreferences,
) : ViewModel() {
    private val local = MutableStateFlow(LocalState())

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
        viewModelScope.launch {
            homeRole.isHomeApp.collect { isHomeApp ->
                local.update { it.copy(picking = it.picking && isHomeApp) }
            }
        }
    }

    fun onEvent(event: OnboardingEvent) {
        when (event) {
            OnboardingEvent.HomeRoleRequested -> Unit
            OnboardingEvent.HomeRoleRequestAnswered -> countAnswer()
            OnboardingEvent.LookAroundRequested -> Unit
            OnboardingEvent.PickFavouritesRequested -> local.update { it.copy(picking = true) }
            OnboardingEvent.PickerDismissed -> local.update { it.copy(picking = false) }
            OnboardingEvent.ReadyPassed -> markFinished()
            OnboardingEvent.RestoreRequested -> local.update { it.copy(restoring = true, restoreStopped = false) }
            OnboardingEvent.RestoreFinished -> markFinishedAfterRestore()
            OnboardingEvent.RestoreStopped -> local.update { it.copy(restoring = false, restoreStopped = true) }
        }
    }

    fun refreshHomeRole() {
        homeRole.refresh()
    }

    private fun countAnswer() {
        viewModelScope.launch {
            homeRole.refresh()
            if (!homeRole.isHomeApp.first()) local.update { it.copy(declines = it.declines + 1) }
        }
    }

    private fun markFinished() {
        if (uiState.value != OnboardingUiState.Ready && uiState.value != OnboardingUiState.Picker) return
        finishFirstRun()
    }

    private fun markFinishedAfterRestore() {
        val screen = uiState.value
        if (screen !is OnboardingUiState.Welcome && screen != OnboardingUiState.Ready) return
        finishFirstRun()
    }

    private fun finishFirstRun() {
        viewModelScope.launch { preferences.markFinished() }
    }

    private fun stateOf(isHomeApp: Boolean, finished: Boolean, local: LocalState): OnboardingUiState = when {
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

    private data class LocalState(
        val declines: Int = 0,
        val picking: Boolean = false,
        val restoring: Boolean = false,
        val restoreStopped: Boolean = false,
    )
}

private const val DECLINES_BEFORE_SETTINGS = 2
