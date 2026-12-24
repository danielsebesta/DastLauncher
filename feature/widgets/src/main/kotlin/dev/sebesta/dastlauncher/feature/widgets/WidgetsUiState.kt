package dev.sebesta.dastlauncher.feature.widgets

import dev.sebesta.dastlauncher.data.widgets.PopupWidgetOwner
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightBounds
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetStackRecord
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetProviderGroup

internal data class WidgetsUiState(
    val homeWidgets: List<WidgetPlacement> = emptyList(),
    val homeStacks: List<WidgetStackRecord> = emptyList(),
    val popupWidgets: List<WidgetPlacement> = emptyList(),
    val providerOwners: Set<String> = emptySet(),
    val picker: WidgetPickerState? = null,
    val options: WidgetOptionsState? = null,
    val stackEditorUuid: String? = null,
    val resizingUuid: String? = null,
    val resizeBounds: WidgetHeightBounds? = null,
    val message: WidgetsMessage? = null,
    val windowHeightDp: Int = WidgetsViewModel.DEFAULT_HEIGHT_DP,
) {
    val homeInline: WidgetPlacement? get() = homeWidgets.firstOrNull()
    val stackEditor: StackEditorState?
        get() = stackEditorUuid?.let { StackEditorState.of(it, homeWidgets, homeStacks) }
    val optionsOpen: Boolean get() = options != null
    val canResize: Boolean get() = options?.canResize == true
    val canReconfigure: Boolean get() = options?.canReconfigure == true
    val resizing: Boolean get() = resizingUuid != null
}

internal data class WidgetPickerState(
    val query: String = "",
    val groups: List<WidgetProviderGroup> = emptyList(),
    val expandedGroupKey: String? = null,
)

internal enum class WidgetsMessage {
    NotAdded,
}
