package dev.sebesta.dastlauncher.core.model

/**
 * What a user profile is to the launcher. The declaration order is the tie-break order for identical labels: personal
 * before work.
 */
enum class ProfileKind {
    Personal,
    Work,

    /** A clone profile, or any other non-private profile the system exposes; treated like [Work]. */
    Clone,
    Private,
}
