package dev.sebesta.dastlauncher.data.notifications.inbox

internal data class NotificationFlags(
    val group: NotificationGroup? = null,
    val ongoingEvent: Boolean = false,
    val clearable: Boolean = true,
    val secret: Boolean = false,
    val privateVisibility: Boolean = false,
    val mediaSession: Boolean = false,
    val autoCancel: Boolean = false,
)
