package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.ProfileRef

internal data class BadgeCount(
    val packageName: String,
    val profile: ProfileRef,
    val count: Int,
    val exceedsCap: Boolean,
) {
    override fun toString(): String =
        "BadgeCount(profile=${profile.kind}, count=$count, exceedsCap=$exceedsCap)"
}
