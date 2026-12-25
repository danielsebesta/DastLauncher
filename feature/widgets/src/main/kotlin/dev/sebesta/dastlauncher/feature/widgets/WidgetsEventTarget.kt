package dev.sebesta.dastlauncher.feature.widgets

import dev.sebesta.dastlauncher.data.widgets.PopupWidgetOwner
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetPlacementMode

internal interface WidgetsEventTarget {
    val placement: WidgetsPlacementTarget

    fun setListening(listening: Boolean)
    fun updateWindowSize(widthDp: Int, heightDp: Int, density: Float)
    fun openPicker(mode: WidgetPlacementMode, owner: PopupWidgetOwner? = null)
    fun closePicker()
    fun updateQuery(query: String)
    fun togglePickerGroup(groupKey: String)
    fun addWidget(selection: ProviderSelection)
    fun setUpWidget(uuid: String)
    fun noteAddAnother()
    fun clearMessage()
}

internal fun dispatchWidgetsEvent(
    event: WidgetsEvent,
    state: WidgetsUiState,
    target: WidgetsEventTarget,
) {
    when (event) {
        WidgetsEvent.Started -> target.setListening(true)

        WidgetsEvent.Stopped -> target.setListening(false)

        is WidgetsEvent.WindowSized -> target.updateWindowSize(event.widthDp, event.heightDp, event.density)

        WidgetsEvent.MessageShown -> target.clearMessage()

        WidgetsEvent.PickerOpened,
        WidgetsEvent.AddAnotherRequested,
        WidgetsEvent.ReplaceRequested,
        is WidgetsEvent.PopupWidgetPickerOpened,
        is WidgetsEvent.ReplaceWidgetRequested,
        WidgetsEvent.PickerClosed,
        is WidgetsEvent.QueryChanged,
        is WidgetsEvent.PickerGroupToggled,
        is WidgetsEvent.ProviderSelected,
        -> dispatchPickerEvent(event, state, target)

        is WidgetsEvent.SetUpRequested -> target.setUpWidget(event.uuid)

        WidgetsEvent.StackWidgetPickerOpened ->
            state.stackEditorUuid?.let { target.openPicker(WidgetPlacementMode.StackWith(it)) }

        else -> dispatchPlacedEvent(event, state, target.placement)
    }
}

private fun dispatchPickerEvent(
    event: WidgetsEvent,
    state: WidgetsUiState,
    target: WidgetsEventTarget,
) {
    when (event) {
        WidgetsEvent.PickerOpened -> target.openPicker(WidgetPlacementMode.Append)

        WidgetsEvent.AddAnotherRequested -> {
            target.noteAddAnother()
            target.openPicker(WidgetPlacementMode.Append)
        }

        WidgetsEvent.ReplaceRequested -> {
            val replaceId = state.options?.uuid ?: state.homeInline?.uuid
            val mode = replaceId?.let(WidgetPlacementMode::Replace) ?: WidgetPlacementMode.Append
            target.openPicker(mode)
        }

        is WidgetsEvent.PopupWidgetPickerOpened ->
            target.openPicker(WidgetPlacementMode.ReplaceAll, event.owner)

        is WidgetsEvent.ReplaceWidgetRequested -> target.openPicker(WidgetPlacementMode.Replace(event.uuid))

        WidgetsEvent.PickerClosed -> target.closePicker()

        is WidgetsEvent.QueryChanged -> target.updateQuery(event.query)

        is WidgetsEvent.PickerGroupToggled -> target.togglePickerGroup(event.groupKey)

        is WidgetsEvent.ProviderSelected -> target.addWidget(event.selection)

        else -> Unit
    }
}

private fun dispatchPlacedEvent(
    event: WidgetsEvent,
    state: WidgetsUiState,
    target: WidgetsPlacementTarget,
) {
    val activeUuid = state.options?.uuid ?: state.homeInline?.uuid
    when (event) {
        WidgetsEvent.OptionsOpened -> target.openOptions(state.homeInline?.uuid)
        is WidgetsEvent.WidgetOptionsOpened -> target.openOptions(event.uuid)
        WidgetsEvent.OptionsClosed -> target.closeOptions()
        WidgetsEvent.ResizeRequested -> target.startResize()
        is WidgetsEvent.HeightChanged -> target.resizeHeight(event.heightDp)
        WidgetsEvent.ResizeFinished -> target.finishResize()
        WidgetsEvent.SettingsRequested -> target.openWidgetConfigure(isSettings = true)
        WidgetsEvent.ReconfigureRequested -> target.openWidgetConfigure(isSettings = false)
        else -> dispatchLayoutOrRemoveEvent(event, activeUuid, target)
    }
}

private fun dispatchLayoutOrRemoveEvent(
    event: WidgetsEvent,
    activeUuid: String?,
    target: WidgetsPlacementTarget,
) {
    when (event) {
        is WidgetsEvent.ReplacesClockChanged -> target.setReplacesClock(activeUuid, event.replacesClock)
        is WidgetsEvent.WidgetReplacesClockRequested -> target.setReplacesClock(event.uuid, event.replacesClock)
        is WidgetsEvent.FillsScreenChanged -> target.setFillsScreen(activeUuid, event.fillsScreen)
        is WidgetsEvent.WidgetFillsScreenRequested -> target.setFillsScreen(event.uuid, event.fillsScreen)
        is WidgetsEvent.FullWidthChanged -> target.setFullWidth(event.fullWidth)
        WidgetsEvent.MoveUpRequested -> target.moveWidget(activeUuid, MOVE_UP_DELTA)
        WidgetsEvent.MoveDownRequested -> target.moveWidget(activeUuid, MOVE_DOWN_DELTA)
        is WidgetsEvent.WidgetMoveUpRequested -> target.moveWidget(event.uuid, MOVE_UP_DELTA)
        is WidgetsEvent.WidgetMoveDownRequested -> target.moveWidget(event.uuid, MOVE_DOWN_DELTA)
        WidgetsEvent.RemoveRequested -> target.removeWidget(activeUuid)
        is WidgetsEvent.RemoveWidgetRequested -> target.removeWidget(event.uuid)
        else -> dispatchStackEvent(event, activeUuid, target)
    }
}

private fun dispatchStackEvent(
    event: WidgetsEvent,
    activeUuid: String?,
    target: WidgetsPlacementTarget,
) {
    when (event) {
        WidgetsEvent.StackEditorRequested -> target.openStackEditor(activeUuid)
        WidgetsEvent.StackEditorClosed -> target.closeStackEditor()
        WidgetsEvent.RemoveFromStackRequested -> target.removeFromStack(activeUuid)
        is WidgetsEvent.WidgetStackEditorRequested -> target.openStackEditor(event.uuid)
        is WidgetsEvent.StackPageAdded -> target.addToStack(event.uuid)
        is WidgetsEvent.StackPageMoved -> target.moveInStack(event.uuid, event.delta)
        is WidgetsEvent.WidgetRemoveFromStackRequested -> target.removeFromStack(event.uuid)
        is WidgetsEvent.StackPageSelected -> target.selectStackPage(event.stackId, event.page)
        else -> Unit
    }
}

private const val MOVE_UP_DELTA = -1
private const val MOVE_DOWN_DELTA = 1
