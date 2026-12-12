package dev.sebesta.dastlauncher.feature.apppopup

/** Where an entry is allowed to appear. The words match the search spec. */
enum class Visibility {
    /** Shown in the app list, on the rail and in search. */
    Shown,

    /** Missing from the app list and the rail, still found by search. */
    SearchOnly,

    /** Missing from the app list, the rail and search. */
    Never,
}
