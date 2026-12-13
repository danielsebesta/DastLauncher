package dev.sebesta.dastlauncher.data.notifications.inbox

/** Flags the caller copied off the posted notification. Media sessions are not shown as notifications. */
internal data class NotificationFlags(
    val group: NotificationGroup? = null,
    val ongoingEvent: Boolean = false,
    val clearable: Boolean = true,
    val secret: Boolean = false,
    val mediaSession: Boolean = false,
    val autoCancel: Boolean = false,
)
