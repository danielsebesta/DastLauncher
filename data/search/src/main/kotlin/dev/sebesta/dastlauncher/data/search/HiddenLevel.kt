package dev.sebesta.dastlauncher.data.search

/** The three visibility levels of an app (rules 42 to 44). */
enum class HiddenLevel {
    Everywhere,
    SearchOnly,

    /** No text finds it, not even its exact name. */
    Never,
}
