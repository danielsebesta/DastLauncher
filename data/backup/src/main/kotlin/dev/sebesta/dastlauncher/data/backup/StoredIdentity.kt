package dev.sebesta.dastlauncher.data.backup

data class StoredIdentity(
    val packageName: String,
    val activityName: String,
    val profile: StoredProfile,
    val profileSerial: Long,
)
