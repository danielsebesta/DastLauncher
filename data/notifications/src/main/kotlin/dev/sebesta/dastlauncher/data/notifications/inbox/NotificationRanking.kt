package dev.sebesta.dastlauncher.data.notifications.inbox

internal data class NotificationRanking(
    val importance: NotificationImportance,
    val matchesInterruptionFilter: Boolean = true,
    val showsBadge: Boolean = true,
    val ranked: Boolean = true,
)
