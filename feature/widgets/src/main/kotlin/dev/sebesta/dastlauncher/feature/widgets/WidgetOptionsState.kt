package dev.sebesta.dastlauncher.feature.widgets

import android.appwidget.AppWidgetProviderInfo
import dev.sebesta.dastlauncher.data.widgets.WidgetStackLimits
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetReconfigurePolicy
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetSettingsPolicy
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.resize.WidgetResizePolicy

internal data class WidgetOptionsState(
    val uuid: String,
    val label: String,
    val canResize: Boolean = false,
    val canReconfigure: Boolean = false,
    val canOpenSettings: Boolean = false,
    val fullWidth: Boolean = false,
    val fillsScreen: Boolean = false,
    val replacesClock: Boolean = false,
    val canMoveUp: Boolean = false,
    val canMoveDown: Boolean = false,
    val inStack: Boolean = false,
    val canAddToStack: Boolean = false,
    val canRemoveFromStack: Boolean = false,
    val popup: Boolean = false,
) {
    val canMove: Boolean get() = canMoveUp || canMoveDown

    val offersFullWidth: Boolean get() = !popup && !replacesClock

    companion object {
        fun from(
            placement: WidgetPlacement,
            allWidgets: List<WidgetPlacement>,
            info: AppWidgetProviderInfo?,
        ): WidgetOptionsState {
            val index = allWidgets.indexOfFirst { it.uuid == placement.uuid }
            val hasMultiple = allWidgets.size > 1 && index >= 0
            val inStack = placement.stackId != null
            val popup = placement.hostAppKey != null
            val canAddToStack = !popup && !inStack && canJoinStack(placement, allWidgets)
            return WidgetOptionsState(
                uuid = placement.uuid,
                label = placement.savedLabel,
                canResize = !popup && WidgetResizePolicy.isVerticallyResizable(info),
                canReconfigure = WidgetReconfigurePolicy.canReconfigure(info),
                canOpenSettings = WidgetSettingsPolicy.hasSettings(info),
                fullWidth = !popup && placement.fullWidth,
                fillsScreen = !popup && placement.fillsScreen,
                replacesClock = !popup && placement.replacesClock,
                canMoveUp = !popup && hasMultiple && index > 0,
                canMoveDown = !popup && hasMultiple && index < allWidgets.lastIndex,
                inStack = inStack,
                canAddToStack = canAddToStack,
                canRemoveFromStack = inStack,
                popup = popup,
            )
        }

        private fun canJoinStack(placement: WidgetPlacement, allWidgets: List<WidgetPlacement>): Boolean {
            if (placement.fillsScreen || placement.replacesClock) return false
            val stackHasRoom = allWidgets
                .filter { it.stackId != null }
                .groupBy { it.stackId }
                .values
                .any { it.size < WidgetStackLimits.MAX_WIDGETS }
            val hasStackPartner = allWidgets.any {
                it.uuid != placement.uuid && it.stackId == null && !it.fillsScreen && !it.replacesClock
            }
            return stackHasRoom || hasStackPartner
        }
    }
}
