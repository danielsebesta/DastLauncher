package dev.sebesta.dastlauncher.feature.widgets.bind

internal sealed interface WidgetPlacementMode {
    data object ReplaceAll : WidgetPlacementMode

    data object Append : WidgetPlacementMode

    data class Replace(val targetUuid: String) : WidgetPlacementMode

    data class StackWith(val anchorUuid: String) : WidgetPlacementMode
}
