package dev.sebesta.dastlauncher.data.notifications.inbox

internal data class NotificationSettings(
    val showSilentOnHome: Boolean = false,
    val showOngoingOnHome: Boolean = false,
    val respectDoNotDisturb: Boolean = true,
)
