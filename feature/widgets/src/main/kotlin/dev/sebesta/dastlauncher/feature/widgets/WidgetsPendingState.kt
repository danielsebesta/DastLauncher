package dev.sebesta.dastlauncher.feature.widgets

import androidx.lifecycle.SavedStateHandle
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetPlacementMode

internal class WidgetsPendingState(private val savedState: SavedStateHandle) {
    fun hasActiveResult(): Boolean =
        savedState.contains(WidgetsViewModel.KEY_PENDING) || savedState.contains(WidgetsViewModel.KEY_RECONFIGURE)

    fun pendingUuid(): String? = savedState.get<String>(WidgetsViewModel.KEY_PENDING)

    fun reconfiguringUuid(): String? = savedState.get<String>(WidgetsViewModel.KEY_RECONFIGURE)

    fun setPendingUuid(uuid: String) {
        savedState[WidgetsViewModel.KEY_PENDING] = uuid
    }

    fun setReconfiguringUuid(uuid: String) {
        savedState[WidgetsViewModel.KEY_RECONFIGURE] = uuid
    }

    fun clearReconfiguringUuid() {
        savedState.remove<String>(WidgetsViewModel.KEY_RECONFIGURE)
    }

    fun saveMode(mode: WidgetPlacementMode) {
        when (mode) {
            WidgetPlacementMode.ReplaceAll -> {
                savedState.remove<String>(KEY_PENDING_REPLACE_UUID)
                savedState[KEY_PENDING_MODE] = MODE_REPLACE_ALL
            }

            WidgetPlacementMode.Append -> {
                savedState.remove<String>(KEY_PENDING_REPLACE_UUID)
                savedState[KEY_PENDING_MODE] = MODE_APPEND
            }

            is WidgetPlacementMode.Replace -> {
                savedState[KEY_PENDING_REPLACE_UUID] = mode.targetUuid
                savedState[KEY_PENDING_MODE] = MODE_REPLACE
            }

            is WidgetPlacementMode.StackWith -> {
                savedState[KEY_PENDING_REPLACE_UUID] = mode.anchorUuid
                savedState[KEY_PENDING_MODE] = MODE_STACK
            }
        }
    }

    fun loadMode(): WidgetPlacementMode = when (savedState.get<String>(KEY_PENDING_MODE)) {
        MODE_REPLACE_ALL -> WidgetPlacementMode.ReplaceAll

        MODE_REPLACE -> savedState.get<String>(KEY_PENDING_REPLACE_UUID)
            ?.let(WidgetPlacementMode::Replace)
            ?: WidgetPlacementMode.Append

        MODE_STACK -> savedState.get<String>(KEY_PENDING_REPLACE_UUID)
            ?.let(WidgetPlacementMode::StackWith)
            ?: WidgetPlacementMode.Append

        else -> WidgetPlacementMode.Append
    }

    fun clearPending() {
        savedState.remove<String>(WidgetsViewModel.KEY_PENDING)
        savedState.remove<String>(KEY_PENDING_MODE)
        savedState.remove<String>(KEY_PENDING_REPLACE_UUID)
    }

    private companion object {
        const val KEY_PENDING_MODE = "pending_placement_mode"
        const val KEY_PENDING_REPLACE_UUID = "pending_replace_uuid"
        const val MODE_REPLACE_ALL = "replace_all"
        const val MODE_APPEND = "append"
        const val MODE_REPLACE = "replace"
        const val MODE_STACK = "stack"
    }
}
