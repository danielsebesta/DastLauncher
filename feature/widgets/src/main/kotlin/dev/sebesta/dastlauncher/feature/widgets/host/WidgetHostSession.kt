package dev.sebesta.dastlauncher.feature.widgets.host

import android.app.Activity
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetProviderInfo
import android.os.Bundle
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetManagerGateway
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import javax.inject.Inject
import javax.inject.Singleton

/** The one host the widget screens share: its listening, its orphan sweep and the views it creates. */
@Singleton
internal class WidgetHostSession @Inject constructor(
    private val host: WidgetHostGateway,
    private val manager: WidgetManagerGateway,
    private val lifecycle: WidgetHostLifecycle,
    private val sweeper: WidgetOrphanSweeper,
) {
    fun onStart() = lifecycle.onStart()

    fun onStop() = lifecycle.onStop()

    fun sweepOrphans(placements: List<WidgetPlacement>) = sweeper.sweep(placements)

    /** The provider behind a placed widget, or null when its app is gone or the id no longer binds. */
    fun infoFor(
        placement: WidgetPlacement,
    ): AppWidgetProviderInfo? = placement.appWidgetId?.let { appWidgetId ->
        // Called during composition; a provider that vanished mid-bind must read as "gone", not crash home.
        runCatching { manager.getAppWidgetInfo(appWidgetId) }.getOrNull()
    }

    fun createView(appWidgetId: Int, info: AppWidgetProviderInfo): AppWidgetHostView = host.createView(
        appWidgetId,
        info,
    )

    fun startConfigure(activity: Activity, appWidgetId: Int, requestCode: Int, options: Bundle?) =
        host.startConfigureActivity(activity, appWidgetId, requestCode, options)
}
