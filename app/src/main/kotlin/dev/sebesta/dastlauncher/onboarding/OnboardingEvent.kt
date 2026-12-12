package dev.sebesta.dastlauncher.onboarding

sealed interface OnboardingEvent {
    /** The welcome screen's "Set as home screen": the host shows the system's home-role or home-app screen. */
    data object HomeRoleRequested : OnboardingEvent

    /** That system screen came back, whatever the answer was (rule 4). */
    data object HomeRoleRequestAnswered : OnboardingEvent

    /** "Look around first": home in the same activity, without the role (rule 5). */
    data object LookAroundRequested : OnboardingEvent

    /** "Start empty" on Ready, or the Home button while it is open: onboarding is finished (rules 7 and 8). */
    data object ReadyPassed : OnboardingEvent
}
