package dev.sebesta.dastlauncher.data.notifications.inbox

import dev.sebesta.dastlauncher.data.notifications.NoticePolicy

internal data class NotificationSettings(
    val showSilentOnHome: Boolean = false,
    val showOngoingOnHome: Boolean = false,
    val policy: NoticePolicy = NoticePolicy.Default,
    val respectDoNotDisturb: Boolean = true,
)
