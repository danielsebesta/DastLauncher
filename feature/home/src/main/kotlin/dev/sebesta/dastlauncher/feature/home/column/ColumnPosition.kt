package dev.sebesta.dastlauncher.feature.home.column

/**
 * What the rail is doing to the column. Where the column is scrolled is the list's own state: at rest, scrolled by the
 * user and parked by a released selection are all just a scroll position (home and rail spec rule 49).
 */
internal sealed interface ColumnPosition {
    data object Free : ColumnPosition

    /** The finger is on the rail at [entry]: 0 is the home entry, 1 and up are the sections in order. */
    data class Scrubbing(val entry: Int) : ColumnPosition
}

internal val ColumnPosition.scrubbedEntry: Int?
    get() = (this as? ColumnPosition.Scrubbing)?.entry
