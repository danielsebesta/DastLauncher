package dev.sebesta.dastlauncher.feature.home.arbiter

internal sealed interface TouchTarget {
    data object Rail : TouchTarget

    data object RailAtBackEdge : TouchTarget

    data object ActionButton : TouchTarget

    data class Row(
        val key: String,
        val favourite: Boolean = false,
        val suggestion: Boolean = false,
        val hasPopup: Boolean = false,
    ) : TouchTarget

    data class RowInRailZone(val row: Row) : TouchTarget

    data object Widget : TouchTarget

    data object Card : TouchTarget

    data object Editor : TouchTarget

    data object Other : TouchTarget

    data object Header : TouchTarget

    data object Gap : TouchTarget
}
