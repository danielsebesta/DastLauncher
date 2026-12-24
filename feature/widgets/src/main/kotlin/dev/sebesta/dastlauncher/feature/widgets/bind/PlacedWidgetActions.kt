package dev.sebesta.dastlauncher.feature.widgets.bind

import android.app.Activity
import android.appwidget.AppWidgetProviderInfo
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacementStore
import dev.sebesta.dastlauncher.feature.widgets.resize.WidgetResizePolicy
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
@Suppress("TooManyFunctions")
internal class PlacedWidgetActions @Inject constructor(
    private val manager: WidgetManagerGateway,
    private val store: WidgetPlacementStore,
) {
    suspend fun beginReconfigure(uuid: String): WidgetBindStep.Reconfigure? =
        beginConfigureForExisting(uuid, WidgetReconfigurePolicy::canReconfigure)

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

    suspend fun onReconfigureResult(uuid: String, resultCode: Int): Boolean {
        val kept = committedRow(uuid) != null
        return kept && resultCode == Activity.RESULT_OK
    }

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

    suspend fun setFillsScreen(uuid: String, fillsScreen: Boolean): Boolean {
        committedRow(uuid) ?: return false
        store.setFillsScreen(uuid, fillsScreen)
        return true
    }

    suspend fun setReplacesClock(uuid: String, replacesClock: Boolean): Boolean {
        committedRow(uuid) ?: return false
        store.setReplacesClock(uuid, replacesClock)
        return true
    }

    suspend fun setFullWidth(uuid: String, fullWidth: Boolean): Boolean {
        committedRow(uuid) ?: return false
        store.setFullWidth(uuid, fullWidth)
        return true
    }

    suspend fun move(uuid: String, delta: Int): Boolean {
        committedRow(uuid) ?: return false
        store.moveOrder(uuid, delta)
        return true
    }

    suspend fun stackTogether(anchorUuid: String, uuid: String): Boolean {
        committedRow(anchorUuid) ?: return false
        committedRow(uuid) ?: return false
        return store.stackTogether(anchorUuid, uuid)
    }

    suspend fun moveInStack(uuid: String, delta: Int): Boolean = store.moveInStack(uuid, delta)

    suspend fun removeFromStack(uuid: String): Boolean {
        committedRow(uuid) ?: return false
        return store.removeFromStack(uuid)
    }

    suspend fun selectStackPage(stackId: String, page: Int) {
        store.selectStackPage(stackId, page)
    }

    private suspend fun committedRow(uuid: String): WidgetPlacement? =
        store.get(uuid)?.takeIf { !it.isPendingConfig }
}
