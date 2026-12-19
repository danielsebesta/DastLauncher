package dev.sebesta.dastlauncher.feature.home.column

internal sealed interface ColumnPosition {
    data object Free : ColumnPosition

    data class Scrubbing(val entry: Int) : ColumnPosition
}

internal val ColumnPosition.scrubbedEntry: Int?
    get() = (this as? ColumnPosition.Scrubbing)?.entry
