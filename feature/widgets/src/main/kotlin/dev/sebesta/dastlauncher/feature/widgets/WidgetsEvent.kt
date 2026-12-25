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

    data class PopupWidgetPickerOpened(val owner: PopupWidgetOwner) : WidgetsEvent

    data class ReplaceWidgetRequested(val uuid: String) : WidgetsEvent

    data class SetUpRequested(val uuid: String) : WidgetsEvent

    data object PickerClosed : WidgetsEvent

    data class QueryChanged(val query: String) : WidgetsEvent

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

    data object StackEditorRequested : WidgetsEvent

    data object StackEditorClosed : WidgetsEvent

    data object StackWidgetPickerOpened : WidgetsEvent

    data object RemoveFromStackRequested : WidgetsEvent

    data class WidgetStackEditorRequested(val uuid: String) : WidgetsEvent

    data class StackPageAdded(val uuid: String) : WidgetsEvent

    data class StackPageMoved(val uuid: String, val delta: Int) : WidgetsEvent

    data class WidgetRemoveFromStackRequested(val uuid: String) : WidgetsEvent

    data class StackPageSelected(val stackId: String, val page: Int) : WidgetsEvent

    data object ResizeRequested : WidgetsEvent

    data class HeightChanged(val heightDp: Int) : WidgetsEvent

    data object ResizeFinished : WidgetsEvent

    data object ReconfigureRequested : WidgetsEvent

    data object RemoveRequested : WidgetsEvent

    data class RemoveWidgetRequested(val uuid: String) : WidgetsEvent

    data object MessageShown : WidgetsEvent
}
