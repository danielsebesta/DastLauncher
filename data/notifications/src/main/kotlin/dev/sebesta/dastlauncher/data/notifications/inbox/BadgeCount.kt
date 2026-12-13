package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.ProfileRef

/**
 * Eligible notification count for one app row.
 * [count] stops at 99 and [exceedsCap] tells the UI to show a 99+ marker.
 */
internal data class BadgeCount(
    val packageName: String,
    val profile: ProfileRef,
    val count: Int,
    val exceedsCap: Boolean,
) {
    /** Notifications spec rule 36: the count is what the badge says; the package may be a private app's. */
    override fun toString(): String =
        "BadgeCount(profile=${profile.kind}, count=$count, exceedsCap=$exceedsCap)"
}
