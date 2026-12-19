package dev.sebesta.dastlauncher.data.backup

/**
 * What this phone can answer for, as an import plan is built.
 *
 * @param liveShortcuts the listed shortcuts the system still publishes on this phone, or null when that
 *   could not be asked (no home role, a locked profile). Null prunes nothing on shortcut grounds: a
 *   restore must not delete a registry it merely could not check. An empty set was asked and answered.
 */
data class DeviceSnapshot(
    val appIndexLoaded: Boolean,
    val installedApps: List<InstalledApp>,
    val installedIconPacks: Set<String>,
    val workProfilePresent: Boolean,
    val liveShortcuts: Set<ShortcutReference>? = null,
)
