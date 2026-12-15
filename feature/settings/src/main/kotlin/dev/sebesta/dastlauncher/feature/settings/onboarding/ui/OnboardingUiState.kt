package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.runtime.Immutable

/**
 * Where onboarding stands: docs/specs/settings-backup-onboarding.md rules 1 to 8 and 11.
 *
 * Onboarding is over after the first run either way: it is marked finished once DastLauncher holds the role, and
 * settings need no flag of its own because every feature reads the role where it needs it.
 */
sealed interface OnboardingUiState {
    /** Neither the role nor the finished flag has reached the screen yet. */
    data object Loading : OnboardingUiState

    /**
     * The welcome screen of a first run (rules 1 to 4).
     *
     * @property roleWasDeclined the system's dialog came back without the role, so the screen adds the line saying
     *   the role can be granted later from Settings.
     * @property opensHomeSettings two declined requests in a row: the system may stop showing its dialog, so the
     *   button opens the system's default-home-app screen instead (rule 4).
     * @property restoring the welcome screen's restore is running over it: the buttons wait, because the import
     *   flow of the backup page owns the screen until it answers (rules 51 to 62).
     * @property restoreStopped the last restore ended without writing: the screen adds the line saying so.
     */
    @Immutable
    data class Welcome(
        val roleWasDeclined: Boolean = false,
        val opensHomeSettings: Boolean = false,
        val restoring: Boolean = false,
        val restoreStopped: Boolean = false,
    ) : OnboardingUiState

    /** The one-time screen once DastLauncher holds the home role, by any path (rules 7 and 8). */
    data object Ready : OnboardingUiState

    /** "Pick favourites" on Ready: the multi-select app list, then home (rule 7). */
    data object Picker : OnboardingUiState

    /** Settings, which need no role: they follow the first run, with or without the role (rules 9 and 11). */
    data object Settings : OnboardingUiState
}
