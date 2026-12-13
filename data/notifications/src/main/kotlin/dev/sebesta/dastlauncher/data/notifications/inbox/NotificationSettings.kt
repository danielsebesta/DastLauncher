package dev.sebesta.dastlauncher.data.notifications.inbox

/** Visibility switches that change what Home shows. Defaults match the spec. */
internal data class NotificationSettings(
    val showSilentOnHome: Boolean = false,
    val showOngoingOnHome: Boolean = false,
    val respectDoNotDisturb: Boolean = true,
)
