package dev.sebesta.dastlauncher.data.backup

data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val profileKind: ProfileKind,
)
