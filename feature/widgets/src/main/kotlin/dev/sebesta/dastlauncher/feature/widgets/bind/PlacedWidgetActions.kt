package dev.sebesta.dastlauncher.feature.widgets.bind

import android.app.Activity
import android.appwidget.AppWidgetProviderInfo
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacementStore
import dev.sebesta.dastlauncher.feature.widgets.resize.WidgetResizePolicy
import javax.inject.Inject
import javax.inject.Singleton

/**
 * What can still be done to a widget that is already placed: resize it within its provider's bounds, run its
 * configure/settings screen again for the same widget id (widgets spec rules 14 and 17), toggle full width, or move
 * it up or down among placed home widgets. None of these actions removes a placement, so backing out of configure
 * never frees the widget id the way cancelling a first configure does.
 */
@Singleton
@Suppress("TooManyFunctions")
internal class PlacedWidgetActions @Inject constructor(
    private val manager: WidgetManagerGateway,
    private val store: WidgetPlacementStore,
) {
    /** The configure screen for [uuid]'s widget, or null when there is nothing to reconfigure. */
    suspend fun beginReconfigure(uuid: String): WidgetBindStep.Reconfigure? =
        beginConfigureForExisting(uuid, WidgetReconfigurePolicy::canReconfigure)

    /** The provider's settings (configure) screen for [uuid]'s widget, or null when none is declared. */
    suspend fun beginWidgetSettings(uuid: String): WidgetBindStep.Reconfigure? =
        beginConfigureForExisting(uuid, WidgetSettingsPolicy::hasSettings)

    private suspend fun beginConfigureForExisting(
        uuid: String,
        allowed: (AppWidgetProviderInfo?) -> Boolean,
    ): WidgetBindStep.Reconfigure? {
        val placement = committedRow(uuid) ?: return null
        val appWidgetId = placement.appWidgetId ?: return null
        val info = runCatching { manager.getAppWidgetInfo(appWidgetId) }.getOrNull() ?: return null
        if (!allowed(info)) return null
        return WidgetBindStep.Reconfigure(uuid, appWidgetId)
    }

    /** True only when the provider accepted the new setup; either answer keeps the placed widget. */
    suspend fun onReconfigureResult(uuid: String, resultCode: Int): Boolean {
        val kept = committedRow(uuid) != null
        return kept && resultCode == Activity.RESULT_OK
    }

    /**
     * Clamps [requestedHeightDp] to the provider's bounds for a window [windowHeightDp] tall and persists it, so
     * the hosted view takes the new height and reports its size. Null when the widget is gone, still being added,
     * or its provider has a fixed height.
     */
    suspend fun resizeHeight(
        uuid: String,
        requestedHeightDp: Int,
        windowHeightDp: Int,
        density: Float,
    ): Int? {
        val placement = committedRow(uuid) ?: return null
        val info = placement.appWidgetId?.let { appWidgetId ->
            runCatching { manager.getAppWidgetInfo(appWidgetId) }.getOrNull()
        } ?: return null
        if (!WidgetResizePolicy.isVerticallyResizable(info)) return null
        val heightDp = WidgetResizePolicy.bounds(info, windowHeightDp, density).clamp(requestedHeightDp)
        store.resize(uuid, heightDp)
        return heightDp
    }

    /** Covers the screen with [uuid], or returns it to the inline slot. Only one placement fills the screen. */
    suspend fun setFillsScreen(uuid: String, fillsScreen: Boolean): Boolean {
        committedRow(uuid) ?: return false
        store.setFillsScreen(uuid, fillsScreen)
        return true
    }

    /** Puts [uuid] in place of the glance clock, or brings the clock back. Only one placement replaces it. */
    suspend fun setReplacesClock(uuid: String, replacesClock: Boolean): Boolean {
        committedRow(uuid) ?: return false
        store.setReplacesClock(uuid, replacesClock)
        return true
    }

    /** Toggles whether [uuid] spans full screen width without side padding. */
    suspend fun setFullWidth(uuid: String, fullWidth: Boolean): Boolean {
        committedRow(uuid) ?: return false
        store.setFullWidth(uuid, fullWidth)
        return true
    }

    /** Reorders [uuid] by [delta] (-1 up, +1 down) among committed widgets on its surface. */
    suspend fun move(uuid: String, delta: Int): Boolean {
        committedRow(uuid) ?: return false
        store.moveOrder(uuid, delta)
        return true
    }

    /** Pages [uuid] into a stack, or into the stack that already has room on its surface. */
    suspend fun addToStack(uuid: String): Boolean {
        committedRow(uuid) ?: return false
        return store.addToStack(uuid)
    }

    /** Takes [uuid] back out of its stack; the stack dissolves when one page remains. */
    suspend fun removeFromStack(uuid: String): Boolean {
        committedRow(uuid) ?: return false
        return store.removeFromStack(uuid)
    }

    /** Remembers which page of [stackId] is showing. */
    suspend fun selectStackPage(stackId: String, page: Int) {
        store.selectStackPage(stackId, page)
    }

    private suspend fun committedRow(uuid: String): WidgetPlacement? =
        store.get(uuid)?.takeIf { !it.isPendingConfig }
}
