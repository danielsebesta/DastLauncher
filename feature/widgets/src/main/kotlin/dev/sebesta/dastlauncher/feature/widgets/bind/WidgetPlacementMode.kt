package dev.sebesta.dastlauncher.feature.widgets.bind

/** How a newly bound widget commits into the home inline list. */
internal sealed interface WidgetPlacementMode {
    data object ReplaceAll : WidgetPlacementMode

    data object Append : WidgetPlacementMode

    data class Replace(val targetUuid: String) : WidgetPlacementMode
}
