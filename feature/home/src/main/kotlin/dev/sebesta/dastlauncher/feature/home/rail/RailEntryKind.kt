package dev.sebesta.dastlauncher.feature.home.rail

internal enum class RailEntryKind {
    /** The star at the top: back to the favourites. */
    Favourites,
    Section,

    /** The circle at the bottom: the "#" section of apps that start with no letter. */
    Symbols,
}
