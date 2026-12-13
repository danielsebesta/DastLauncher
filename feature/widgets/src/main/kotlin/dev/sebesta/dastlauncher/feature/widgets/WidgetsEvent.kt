package dev.sebesta.dastlauncher.feature.widgets

import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection

internal sealed interface WidgetsEvent {
    data object Started : WidgetsEvent

    data object Stopped : WidgetsEvent

    data class WindowSized(val widthDp: Int, val heightDp: Int) : WidgetsEvent

    data object PickerOpened : WidgetsEvent

    data object PickerClosed : WidgetsEvent

    data class QueryChanged(val query: String) : WidgetsEvent

    data class ProviderSelected(val selection: ProviderSelection) : WidgetsEvent

    data object OptionsOpened : WidgetsEvent

    data object OptionsClosed : WidgetsEvent

    data object RemoveRequested : WidgetsEvent

    data object MessageShown : WidgetsEvent
}
