package dev.sebesta.dastlauncher.data.library

/**
 * Personal and work can be stored. [Private] is refused and never written: nothing about Private Space is persisted.
 * Callers treat a clone profile as [Work] before it reaches this store.
 */
enum class ProfileKind {
    Personal,
    Work,
    Private,
}
