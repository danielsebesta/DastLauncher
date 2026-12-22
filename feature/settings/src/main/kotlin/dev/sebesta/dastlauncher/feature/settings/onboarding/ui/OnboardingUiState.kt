package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardState

internal sealed interface OnboardingUiState {
    data object Loading : OnboardingUiState

    @Immutable
    data class Wizard(val state: WizardState) : OnboardingUiState

    data object Settings : OnboardingUiState
}
