package dev.sebesta.dastlauncher.feature.home.applist

internal sealed interface AppListInput {
    /** A finger came down on the rail strip. */
    data object RailTouched : AppListInput

    /** The finger left the rail; [atTop] says the column is back at its start (the favourites entry). */
    data class RailReleased(val atTop: Boolean) : AppListInput

    /** A jump with no finger on the rail: the slider, a key or an accessibility action. Entry 0 is home. */
    data class JumpedTo(val entry: Int) : AppListInput

    /** Back, predictive back, a Home press or home being stopped. */
    data object ReturnedToRest : AppListInput

    /** The column reached its start or left it while nobody was on the rail. */
    data class ColumnAtTopChanged(val atTop: Boolean) : AppListInput
}
