package dev.sebesta.dastlauncher.core.model

data class AppEntryId(
    val packageName: String,
    val activityName: String,
    val profileSerial: Long,
)
