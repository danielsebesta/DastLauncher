package dev.sebesta.dastlauncher.core.model

/**
 * One launchable activity as every surface shows it.
 *
 * @property label the name every surface shows: the user's custom label when there is one, otherwise the system label
 *   in the current language, cleaned of invisible characters; the package name when the app has none.
 * @property systemLabel the system's label, kept so that search still finds a renamed app by its original name
 *   (app index rule 29).
 * @property section the section the entry files under, such as "A", "Ch" or [AppSection.OTHER].
 * @property hiddenLevel how the entry appears outside favourites, set from the app sheet (app index rules 31 to 34).
 * @property loadingPercent the progress of an incremental install, or null once the app is fully loaded.
 * @property isProfilePaused the entry's profile is paused (work apps turned off).
 * @property isNew the "New" tag: installed recently and not launched from DastLauncher since.
 * @property isSystemApp preinstalled: the package came with the system image, updated since or not.
 * @property isUpdatedSystemApp a preinstalled package with an update installed over it, which can be uninstalled.
 * @property isSelf DastLauncher's own entry: it opens settings instead of launching an app, and it can never be
 *   hidden, renamed or uninstalled, so settings always stays reachable (app index spec rule 2).
 * @property firstInstallTimeMillis when the package was first installed, in epoch milliseconds, or 0 when unknown
 *   (always 0 for private entries, whose install time never leaves the private state).
 */
data class AppEntry(
    val id: AppEntryId,
    val label: String,
    val profileKind: ProfileKind,
    val section: String,
    val systemLabel: String = label,
    val hiddenLevel: HiddenLevel = HiddenLevel.Shown,
    val isSuspended: Boolean = false,
    val isArchived: Boolean = false,
    val loadingPercent: Int? = null,
    val isProfilePaused: Boolean = false,
    val isNew: Boolean = false,
    val isSystemApp: Boolean = false,
    val isUpdatedSystemApp: Boolean = false,
    val isSelf: Boolean = false,
    val firstInstallTimeMillis: Long = 0,
) {
    /** The system can uninstall something: the whole app, or a preinstalled app's updates. */
    val canBeUninstalled: Boolean
        get() = !isSystemApp || isUpdatedSystemApp

    /**
     * Never the label, the package or the section: a Private Space entry's name may not reach a log line, an exception
     * message or a test-failure message (app index spec rule 65, AGENTS.md hard rule 3). Only the flags are printed.
     */
    override fun toString(): String = if (profileKind == ProfileKind.Private) {
        // Rule 65: a private entry prints a type name and a count, never its label, package or section.
        "AppEntry(profileKind=$profileKind, count=1)"
    } else {
        "AppEntry(profileKind=$profileKind, isSuspended=$isSuspended, isArchived=$isArchived, " +
            "isProfilePaused=$isProfilePaused, isNew=$isNew, isSystemApp=$isSystemApp, " +
            "isUpdatedSystemApp=$isUpdatedSystemApp, isSelf=$isSelf)"
    }
}
