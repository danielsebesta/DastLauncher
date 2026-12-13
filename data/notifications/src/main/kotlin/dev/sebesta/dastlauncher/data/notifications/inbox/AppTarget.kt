package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.ProfileRef

/** App row a notification belongs to, as the caller already resolved it. */
internal data class AppTarget(
    val packageName: String,
    val label: String,
    val profile: ProfileRef,
    val suspended: Boolean = false,
) {
    /** Notifications spec rule 36: the package and the label are the app's, and a private one's stay in memory. */
    override fun toString(): String = "AppTarget(profile=${profile.kind}, suspended=$suspended)"
}
