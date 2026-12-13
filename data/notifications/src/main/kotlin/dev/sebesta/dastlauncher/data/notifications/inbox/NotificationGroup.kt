package dev.sebesta.dastlauncher.data.notifications.inbox

/** Group key shared by a summary and its children for one package and profile. */
internal data class NotificationGroup(
    val key: String,
    val summary: Boolean = false,
)
