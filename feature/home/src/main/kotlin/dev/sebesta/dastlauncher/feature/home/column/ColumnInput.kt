package dev.sebesta.dastlauncher.feature.home.column

internal sealed interface ColumnInput {
    data class Selected(val entry: Int) : ColumnInput

    data object Released : ColumnInput

    data object Cancelled : ColumnInput

    data object ReturnedToRest : ColumnInput

    data class OpenedAt(val entry: Int) : ColumnInput
}
