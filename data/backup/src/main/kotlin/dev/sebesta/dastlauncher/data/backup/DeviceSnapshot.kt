package dev.sebesta.dastlauncher.data.backup

data class DeviceSnapshot(
    val appIndexLoaded: Boolean,
    val installedApps: List<InstalledApp>,
    val installedIconPacks: Set<String>,
    val workProfilePresent: Boolean,
    val liveShortcuts: Set<ShortcutReference>? = null,
    val iconNotations: IconNotationReader = IconNotationReader { IconNotation() },
)
