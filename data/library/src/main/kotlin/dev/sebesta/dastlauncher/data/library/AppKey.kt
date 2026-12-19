package dev.sebesta.dastlauncher.data.library

data class AppKey(
    val packageName: String,
    val activityClass: String,
    val profile: ProfileKind,
)
