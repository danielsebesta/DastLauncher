package dev.sebesta.dastlauncher.core.datastore

/** What the install-ID check found when the process started (settings rules 66–68). */
enum class InstallState(
    /** True when stored data was discarded because it came from another install. */
    val transferredDataFound: Boolean,
) {
    /** Both copies of the ID were missing: a fresh install, and a new ID was written to both. */
    FreshInstall(transferredDataFound = false),

    /** Both copies were present and equal: nothing stored was touched. */
    Unchanged(transferredDataFound = false),

    /** The data came from another install: everything stored was deleted and a new ID went to both copies. */
    TransferredDataDiscarded(transferredDataFound = true),

    /** Only the settings copy was missing, so nothing was discarded and the reference copy was written back. */
    SettingsCopyRestored(transferredDataFound = false),
}
