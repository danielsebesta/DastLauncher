package dev.sebesta.dastlauncher.core.model

/**
 * One launchable activity as every surface shows it.
 *
 * @property label the system label in the current language, cleaned of invisible characters; the package name when
 *   the app has none.
 * @property section the section the entry files under, such as "A", "Ch" or [AppSection.OTHER].
 * @property loadingPercent the progress of an incremental install, or null once the app is fully loaded.
 * @property isProfilePaused the entry's profile is paused (work apps turned off).
 * @property isNew the "New" tag: installed recently and not launched from DastLauncher since.
 * @property isSystemApp part of the system image, so it cannot be uninstalled.
 * @property isSelf DastLauncher's own entry: it opens settings instead of launching an app, and it can never be
 *   hidden, renamed or uninstalled, so settings always stays reachable (app index spec rule 2).
 */
data class AppEntry(
    val id: AppEntryId,
    val label: String,
    val profileKind: ProfileKind,
    val section: String,
    val isSuspended: Boolean = false,
    val isArchived: Boolean = false,
    val loadingPercent: Int? = null,
    val isProfilePaused: Boolean = false,
    val isNew: Boolean = false,
    val isSystemApp: Boolean = false,
    val isSelf: Boolean = false,
) {
    /**
     * Never the label, the package or the section: a Private Space entry's name may not reach a log line, an exception
     * message or a test-failure message (app index spec rule 65, AGENTS.md hard rule 3). Only the flags are printed.
     */
    override fun toString(): String =
        "AppEntry(profileKind=$profileKind, isSuspended=$isSuspended, isArchived=$isArchived, " +
            "isProfilePaused=$isProfilePaused, isNew=$isNew, isSystemApp=$isSystemApp, isSelf=$isSelf)"
}
