package dev.sebesta.dastlauncher.feature.widgets

import dev.sebesta.dastlauncher.data.widgets.WidgetHeightBounds
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetProviderGroup

internal data class WidgetsUiState(
    val homeInline: WidgetPlacement? = null,
    val picker: WidgetPickerState? = null,
    val optionsOpen: Boolean = false,
    val canResize: Boolean = false,
    val canReconfigure: Boolean = false,
    val resizing: Boolean = false,
    val resizeBounds: WidgetHeightBounds? = null,
    val message: WidgetsMessage? = null,
)

internal data class WidgetPickerState(
    val query: String = "",
    val groups: List<WidgetProviderGroup> = emptyList(),
)

internal enum class WidgetsMessage {
    NotAdded,
}
