package dev.sebesta.dastlauncher.core.inbox

/** Profile that owns a notification or media session. Private Space stays off Home; work and clone do not. */
enum class ProfileKind {
    PERSONAL,
    WORK,
    CLONE,
    PRIVATE,
}
