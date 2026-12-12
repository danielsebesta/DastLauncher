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
)
