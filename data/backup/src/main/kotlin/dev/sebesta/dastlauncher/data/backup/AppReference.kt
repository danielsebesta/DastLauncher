package dev.sebesta.dastlauncher.data.backup

data class AppReference(
    val packageName: String,
    val activityName: String,
    val profileKind: ProfileKind,
)
