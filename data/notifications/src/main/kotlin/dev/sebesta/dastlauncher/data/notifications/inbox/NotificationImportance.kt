package dev.sebesta.dastlauncher.data.notifications.inbox

/** Ranking importance, lowest first, so silent and normal can be compared without Android constants. */
internal enum class NotificationImportance {
    NONE,
    MIN,
    LOW,
    DEFAULT,
    HIGH,
    MAX,
}
