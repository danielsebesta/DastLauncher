package dev.sebesta.dastlauncher.feature.widgets

import android.appwidget.AppWidgetProviderInfo
import dev.sebesta.dastlauncher.data.widgets.WidgetStackLimits
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetReconfigurePolicy
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetSettingsPolicy
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.resize.WidgetResizePolicy

/**
 * Which actions the widget options sheet offers for one placed widget (W4 and W5).
 *
 * - "Widget settings" appears only when the provider declares a configure activity.
 * - "Move" (up/down) appears only when there is at least one other placed home widget to reorder against.
 * - "Resize" appears when the provider is vertically resizable; otherwise "Fixed height" is shown.
 * - "Reconfigure" appears when the provider supports reconfiguration.
 * - "Replace clock", "Fill screen", "Full width", "Add another widget", "Replace widget", and "Remove" always appear.
 */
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
    /** The widget lives inside a popup: no clock, fill, width, move, stack or add-another rows apply. */
    val popup: Boolean = false,
) {
    val canMove: Boolean get() = canMoveUp || canMoveDown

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
                // A popup widget is capped by its popup and never resizes, moves, stacks or fills (W7 and W8).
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
