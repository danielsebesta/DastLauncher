package dev.sebesta.dastlauncher.data.library

/** One launchable activity in one profile. The activity class distinguishes two entry points of the same package. */
data class AppKey(
    val packageName: String,
    val activityClass: String,
    val profile: ProfileKind,
)
