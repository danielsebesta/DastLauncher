package dev.sebesta.dastlauncher.core.inbox

/**
 * Eligible notification count for one app row.
 * [count] stops at 99 and [exceedsCap] tells the UI to show a 99+ marker.
 */
data class BadgeCount(
    val packageName: String,
    val profile: ProfileRef,
    val count: Int,
    val exceedsCap: Boolean,
)
