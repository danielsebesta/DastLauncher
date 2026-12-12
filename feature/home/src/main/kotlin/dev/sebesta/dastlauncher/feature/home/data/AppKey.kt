package dev.sebesta.dastlauncher.feature.home.data

/** Identifies one launchable activity in one profile (app index spec rule 1). */
data class AppKey(
    val packageName: String,
    val activityName: String,
    val profileSerial: Long,
)
