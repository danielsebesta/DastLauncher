package dev.sebesta.dastlauncher.core.inbox

/** Group key shared by a summary and its children for one package and profile. */
data class NotificationGroup(
    val key: String,
    val summary: Boolean = false,
)
