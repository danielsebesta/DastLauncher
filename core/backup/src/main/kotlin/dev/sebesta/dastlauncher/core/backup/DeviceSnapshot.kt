package dev.sebesta.dastlauncher.core.backup

data class DeviceSnapshot(
    val appIndexLoaded: Boolean,
    val installedApps: List<InstalledApp>,
    val installedIconPacks: Set<String>,
    val workProfilePresent: Boolean,
)
