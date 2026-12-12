package dev.sebesta.dastlauncher.core.inbox

/** Visibility switches that change what Home shows. Defaults match the spec. */
data class NotificationSettings(
    val showSilentOnHome: Boolean = false,
    val showOngoingOnHome: Boolean = false,
    val respectDoNotDisturb: Boolean = true,
)
