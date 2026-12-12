package dev.sebesta.dastlauncher.core.backup

data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val profileKind: ProfileKind,
)
