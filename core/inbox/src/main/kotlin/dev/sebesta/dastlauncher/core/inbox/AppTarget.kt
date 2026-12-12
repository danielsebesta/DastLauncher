package dev.sebesta.dastlauncher.core.inbox

/** App row a notification belongs to, as the caller already resolved it. */
data class AppTarget(
    val packageName: String,
    val label: String,
    val profile: ProfileRef,
    val suspended: Boolean = false,
) {
    /** Notifications spec rule 36: the package and the label are the app's, and a private one's stay in memory. */
    override fun toString(): String = "AppTarget(profile=${profile.kind}, suspended=$suspended)"
}
