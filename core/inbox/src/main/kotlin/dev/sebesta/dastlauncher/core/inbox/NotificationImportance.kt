package dev.sebesta.dastlauncher.core.inbox

/** Ranking importance, lowest first, so silent and normal can be compared without Android constants. */
enum class NotificationImportance {
    NONE,
    MIN,
    LOW,
    DEFAULT,
    HIGH,
    MAX,
}
