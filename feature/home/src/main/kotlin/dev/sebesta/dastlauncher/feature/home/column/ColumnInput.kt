package dev.sebesta.dastlauncher.feature.home.column

internal sealed interface ColumnInput {
    data class Selected(val entry: Int) : ColumnInput

    data object Released : ColumnInput

    data object Cancelled : ColumnInput

    /** Back, Home, or Home being stopped. */
    data object ReturnedToRest : ColumnInput

    /** The accessibility action "Open app list": the column parks at [entry] with no finger on the rail. */
    data class OpenedAt(val entry: Int) : ColumnInput
}
