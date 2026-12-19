package dev.sebesta.dastlauncher.feature.home.column

internal sealed interface ColumnEffect {
    data object RememberPosition : ColumnEffect

    data class ShowEntry(val entry: Int) : ColumnEffect

    data object RestorePosition : ColumnEffect

    data object ReturnToRest : ColumnEffect
}
