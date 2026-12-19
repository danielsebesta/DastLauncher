package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.runtime.Immutable

sealed interface OnboardingUiState {
    data object Loading : OnboardingUiState

    @Immutable
    data class Welcome(
        val roleWasDeclined: Boolean = false,
        val opensHomeSettings: Boolean = false,
        val restoring: Boolean = false,
        val restoreStopped: Boolean = false,
    ) : OnboardingUiState

    data object Ready : OnboardingUiState

    data object Picker : OnboardingUiState

    data object Settings : OnboardingUiState
}
