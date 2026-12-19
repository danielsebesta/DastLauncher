package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.ProfileRef

internal data class AppTarget(
    val packageName: String,
    val label: String,
    val profile: ProfileRef,
    val suspended: Boolean = false,
) {
    override fun toString(): String = "AppTarget(profile=${profile.kind}, suspended=$suspended)"
}
