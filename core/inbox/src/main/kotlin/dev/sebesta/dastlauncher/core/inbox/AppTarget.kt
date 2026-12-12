package dev.sebesta.dastlauncher.core.inbox

/** App row a notification belongs to, as the caller already resolved it. */
data class AppTarget(
    val packageName: String,
    val label: String,
    val profile: ProfileRef,
    val suspended: Boolean = false,
)
