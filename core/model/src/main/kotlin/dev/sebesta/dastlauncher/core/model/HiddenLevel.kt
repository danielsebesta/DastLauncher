package dev.sebesta.dastlauncher.core.model

/**
 * How an entry appears outside favourites. Hiding never removes the entry from favourites or folders; it is about the
 * app list, the rail and search (app index rules 31 to 34).
 */
enum class HiddenLevel {
    /** In the app list, on the rail and in search. The default, and the only level a private app can have. */
    Shown,

    /** Out of the app list and the rail, still in search. */
    SearchOnly,

    /** Out of the app list, the rail and search. */
    Never,
}
