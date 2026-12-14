package dev.sebesta.dastlauncher.feature.widgets

import dev.sebesta.dastlauncher.data.widgets.WidgetHeightBounds
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetProviderGroup

internal data class WidgetsUiState(
    val homeWidgets: List<WidgetPlacement> = emptyList(),
    val picker: WidgetPickerState? = null,
    val options: WidgetOptionsState? = null,
    val resizingUuid: String? = null,
    val resizeBounds: WidgetHeightBounds? = null,
    val message: WidgetsMessage? = null,
    val windowHeightDp: Int = WidgetsViewModel.DEFAULT_HEIGHT_DP,
    /** Set when the user asks a widget to replace the clock, until the host has taken the request. */
    val replaceClockUuid: String? = null,
) {
    val homeInline: WidgetPlacement? get() = homeWidgets.firstOrNull()
    val optionsOpen: Boolean get() = options != null
    val canResize: Boolean get() = options?.canResize == true
    val canReconfigure: Boolean get() = options?.canReconfigure == true
    val resizing: Boolean get() = resizingUuid != null
}

internal data class WidgetPickerState(
    val query: String = "",
    val groups: List<WidgetProviderGroup> = emptyList(),
    /** [dev.sebesta.dastlauncher.feature.widgets.picker.pickerGroupKey] of the open app row, if any. */
    val expandedGroupKey: String? = null,
)

internal enum class WidgetsMessage {
    NotAdded,
}
