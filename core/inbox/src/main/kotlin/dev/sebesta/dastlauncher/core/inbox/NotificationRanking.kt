package dev.sebesta.dastlauncher.core.inbox

/** Ranking facts the caller read. [matchesInterruptionFilter] is false when Do Not Disturb suppressed it. */
data class NotificationRanking(
    val importance: NotificationImportance,
    val matchesInterruptionFilter: Boolean = true,
)
