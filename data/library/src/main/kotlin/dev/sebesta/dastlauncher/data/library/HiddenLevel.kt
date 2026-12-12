package dev.sebesta.dastlauncher.data.library

/**
 * How an app entry appears outside favourites. Hiding never removes the entry from favourites or folders.
 * [Shown] is the default and is not stored.
 */
enum class HiddenLevel {
    /** In the app list, on the rail and in search. */
    Shown,

    /** Out of the app list and the rail, still in search. */
    SearchOnly,

    /** Out of the app list, the rail and search. */
    Never,
}
