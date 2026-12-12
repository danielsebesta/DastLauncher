package dev.sebesta.dastlauncher.core.model

enum class AppIndexStatus {
    /** The first snapshot has not completed yet. */
    Loading,
    Ready,

    /** The cold-start snapshot has kept failing for too long; retries continue in the background. */
    Unavailable,
}
