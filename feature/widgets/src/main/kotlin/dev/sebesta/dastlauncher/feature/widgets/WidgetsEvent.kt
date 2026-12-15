package dev.sebesta.dastlauncher.feature.widgets

import dev.sebesta.dastlauncher.data.widgets.PopupWidgetOwner
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection

internal sealed interface WidgetsEvent {
    data object Started : WidgetsEvent

    data object Stopped : WidgetsEvent

    data class WindowSized(val widthDp: Int, val heightDp: Int, val density: Float) : WidgetsEvent

    data object PickerOpened : WidgetsEvent

    data object AddAnotherRequested : WidgetsEvent

    data object ReplaceRequested : WidgetsEvent

    /** The app sheet's or folder sheet's "Add widget": the picker opens filtered to [owner]'s providers. */
    data class PopupWidgetPickerOpened(val owner: PopupWidgetOwner) : WidgetsEvent

    data class ReplaceWidgetRequested(val uuid: String) : WidgetsEvent

    data object PickerClosed : WidgetsEvent

    data class QueryChanged(val query: String) : WidgetsEvent

    /** Opens that app's widget previews, or closes them when the row is already open. */
    data class PickerGroupToggled(val groupKey: String) : WidgetsEvent

    data class ProviderSelected(val selection: ProviderSelection) : WidgetsEvent

    data object OptionsOpened : WidgetsEvent

    data class WidgetOptionsOpened(val uuid: String) : WidgetsEvent

    data object OptionsClosed : WidgetsEvent

    data object SettingsRequested : WidgetsEvent

    data class ReplacesClockChanged(val replacesClock: Boolean) : WidgetsEvent

    data class WidgetReplacesClockRequested(val uuid: String, val replacesClock: Boolean) : WidgetsEvent

    data class FillsScreenChanged(val fillsScreen: Boolean) : WidgetsEvent

    data class WidgetFillsScreenRequested(val uuid: String, val fillsScreen: Boolean) : WidgetsEvent

    data class FullWidthChanged(val fullWidth: Boolean) : WidgetsEvent

    data object MoveUpRequested : WidgetsEvent

    data object MoveDownRequested : WidgetsEvent

    data class WidgetMoveUpRequested(val uuid: String) : WidgetsEvent

    data class WidgetMoveDownRequested(val uuid: String) : WidgetsEvent

    data object AddToStackRequested : WidgetsEvent

    data object RemoveFromStackRequested : WidgetsEvent

    data class WidgetAddToStackRequested(val uuid: String) : WidgetsEvent

    data class WidgetRemoveFromStackRequested(val uuid: String) : WidgetsEvent

    data class StackPageSelected(val stackId: String, val page: Int) : WidgetsEvent

    data object ResizeRequested : WidgetsEvent

    /** A height the resize frame settled on: a stepper tap, or a handle drag ending. Clamped before it persists. */
    data class HeightChanged(val heightDp: Int) : WidgetsEvent

    data object ResizeFinished : WidgetsEvent

    data object ReconfigureRequested : WidgetsEvent

    data object RemoveRequested : WidgetsEvent

    data class RemoveWidgetRequested(val uuid: String) : WidgetsEvent

    data object MessageShown : WidgetsEvent
}
