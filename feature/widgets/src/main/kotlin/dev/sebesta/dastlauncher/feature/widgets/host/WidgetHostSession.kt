package dev.sebesta.dastlauncher.feature.widgets.host

import android.app.Activity
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetProviderInfo
import android.os.Bundle
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetManagerGateway
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class WidgetHostSession @Inject constructor(
    private val host: WidgetHostGateway,
    private val manager: WidgetManagerGateway,
    private val lifecycle: WidgetHostLifecycle,
    private val sweeper: WidgetOrphanSweeper,
) {
    val providerChanges: StateFlow<Int> get() = host.providerChanges

    fun onStart() = lifecycle.onStart()

    fun onStop() = lifecycle.onStop()

    fun sweepOrphans(placements: List<WidgetPlacement>) = sweeper.sweep(placements)

    fun infoFor(
        placement: WidgetPlacement,
    ): AppWidgetProviderInfo? = placement.appWidgetId?.let { appWidgetId ->
        runCatching { manager.getAppWidgetInfo(appWidgetId) }.getOrNull()
    }

    fun createView(appWidgetId: Int, info: AppWidgetProviderInfo): AppWidgetHostView = host.createView(
        appWidgetId,
        info,
    )

    fun startConfigure(activity: Activity, appWidgetId: Int, requestCode: Int, options: Bundle?) =
        host.startConfigureActivity(activity, appWidgetId, requestCode, options)
}
