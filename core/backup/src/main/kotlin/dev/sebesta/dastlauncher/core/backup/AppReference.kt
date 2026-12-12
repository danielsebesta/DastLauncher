package dev.sebesta.dastlauncher.core.backup

data class AppReference(
    val packageName: String,
    val activityName: String,
    val profileKind: ProfileKind,
)
