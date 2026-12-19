package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

sealed interface OnboardingEvent {
    data object HomeRoleRequested : OnboardingEvent

    data object HomeRoleRequestAnswered : OnboardingEvent

    data object LookAroundRequested : OnboardingEvent

    data object PickFavouritesRequested : OnboardingEvent

    data object PickerDismissed : OnboardingEvent

    data object ReadyPassed : OnboardingEvent

    data object RestoreRequested : OnboardingEvent

    data object RestoreFinished : OnboardingEvent

    data object RestoreStopped : OnboardingEvent
}
