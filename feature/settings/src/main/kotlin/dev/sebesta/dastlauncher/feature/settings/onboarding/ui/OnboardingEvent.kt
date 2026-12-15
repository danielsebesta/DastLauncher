package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

sealed interface OnboardingEvent {
    /** The welcome screen's "Set as home screen": the host shows the system's home-role or home-app screen. */
    data object HomeRoleRequested : OnboardingEvent

    /** That system screen came back, whatever the answer was (rule 4). */
    data object HomeRoleRequestAnswered : OnboardingEvent

    /** "Look around first": the host opens home, without the role (rule 5). */
    data object LookAroundRequested : OnboardingEvent

    /** "Pick favourites" on Ready: the app picker opens (rule 7). */
    data object PickFavouritesRequested : OnboardingEvent

    /** Back from the picker: Ready again, with nothing written. */
    data object PickerDismissed : OnboardingEvent

    /** "Start empty" on Ready, the picker's "Done", or the Home button while Ready is open: the first run is over. */
    data object ReadyPassed : OnboardingEvent

    /** "Restore from backup" on the welcome screen: the host opens the system's open-document picker (rule 51). */
    data object RestoreRequested : OnboardingEvent

    /** The import applied a file: the first run is over and home shows what the file brought back (rules 7 and 59). */
    data object RestoreFinished : OnboardingEvent

    /**
     * The import stopped without writing anything: a cancelled picker, a dismissed refusal, a cancelled
     * confirmation or a write that failed. The welcome screen stays with its line saying nothing was restored.
     */
    data object RestoreStopped : OnboardingEvent
}
