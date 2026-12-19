package dev.sebesta.dastlauncher.feature.home.applist

internal sealed interface AppListInput {
    data object RailTouched : AppListInput

    data class RailReleased(val atTop: Boolean) : AppListInput

    data class JumpedTo(val entry: Int) : AppListInput

    data object ReturnedToRest : AppListInput

    data class ColumnAtTopChanged(val atTop: Boolean) : AppListInput
}
