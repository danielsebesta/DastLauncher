package dev.sebesta.dastlauncher.core.inbox

/** Flags the caller copied off the posted notification. Media sessions are not shown as notifications. */
data class NotificationFlags(
    val group: NotificationGroup? = null,
    val ongoingEvent: Boolean = false,
    val clearable: Boolean = true,
    val secret: Boolean = false,
    val mediaSession: Boolean = false,
    val autoCancel: Boolean = false,
)
