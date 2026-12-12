package dev.sebesta.dastlauncher.core.model

/**
 * The identity of one launchable activity in one profile. [profileSerial] is the profile's serial number, which the
 * system never reuses, so the identity stays valid across reboots.
 */
data class AppEntryId(
    val packageName: String,
    val activityName: String,
    val profileSerial: Long,
)
