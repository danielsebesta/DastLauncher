package dev.sebesta.dastlauncher.feature.home.rail

internal enum class RailEntryKind {
    /** The star at the top: back to the favourites. */
    Favourites,
    Section,

    /** The circle for the "#" section of apps that start with no letter. */
    Symbols,

    /** The gear after "#": jumps to the terminal Settings section (home and rail spec rule 18). */
    Settings,
}
