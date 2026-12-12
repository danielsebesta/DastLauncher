package dev.sebesta.dastlauncher.feature.home.column

internal sealed interface ColumnEffect {
    /** Note where the column is, so a cancelled touch can put it back. */
    data object RememberPosition : ColumnEffect

    /** Move the column at once so that [entry] is at the landing line; entry 0 is the column at rest. */
    data class ShowEntry(val entry: Int) : ColumnEffect

    data object RestorePosition : ColumnEffect

    data object ReturnToRest : ColumnEffect
}
