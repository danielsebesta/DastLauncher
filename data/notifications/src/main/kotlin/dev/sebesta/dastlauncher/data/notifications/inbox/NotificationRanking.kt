package dev.sebesta.dastlauncher.data.notifications.inbox

/** Ranking facts the caller read. [matchesInterruptionFilter] is false when Do Not Disturb suppressed it. */
internal data class NotificationRanking(
    val importance: NotificationImportance,
    val matchesInterruptionFilter: Boolean = true,
)
