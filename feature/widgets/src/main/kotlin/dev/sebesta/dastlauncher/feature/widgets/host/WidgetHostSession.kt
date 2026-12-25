package dev.sebesta.dastlauncher.feature.widgets.host

import android.app.Activity
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetProviderInfo
import android.os.Bundle
import dev.sebesta.dastlauncher.data.widgets.WidgetBindingState
import dev.sebesta.dastlauncher.data.widgets.WidgetObservation
import dev.sebesta.dastlauncher.feature.widgets.bind.InstalledProvider
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetManagerGateway
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetProviderLookup
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class WidgetHostSession @Inject constructor(
    private val host: WidgetHostGateway,
    private val manager: WidgetManagerGateway,
    private val lifecycle: WidgetHostLifecycle,
    private val sweeper: WidgetOrphanSweeper,
    private val lookup: WidgetProviderLookup,
) {
    private val starts = MutableStateFlow(0)

    val providerChanges: StateFlow<Int> get() = host.providerChanges

    val startCount: StateFlow<Int> = starts.asStateFlow()

    fun onStart() {
        lifecycle.onStart()
        starts.update { it + 1 }
    }

    fun onStop() = lifecycle.onStop()

    fun sweepOrphans(placements: List<WidgetPlacement>) = sweeper.sweep(placements)

    fun infoFor(
        placement: WidgetPlacement,
    ): AppWidgetProviderInfo? = placement.appWidgetId?.let { appWidgetId ->
        runCatching { manager.getAppWidgetInfo(appWidgetId) }.getOrNull()
    }

    fun installedProvider(placement: WidgetPlacement): InstalledProvider? = lookup.find(placement)

    fun observe(placement: WidgetPlacement, info: AppWidgetProviderInfo?): WidgetObservation = WidgetObservation(
        providerInstalled = info != null || installedProvider(placement) != null,
        binding = when {
            placement.isPendingConfig -> WidgetBindingState.Interrupted
            placement.appWidgetId == null -> WidgetBindingState.Unbound
            info == null -> WidgetBindingState.Stale
            else -> WidgetBindingState.Finished
        },
    )

    fun createView(appWidgetId: Int, info: AppWidgetProviderInfo): AppWidgetHostView = host.createView(
        appWidgetId,
        info,
    )

    fun startConfigure(activity: Activity, appWidgetId: Int, requestCode: Int, options: Bundle?) =
        host.startConfigureActivity(activity, appWidgetId, requestCode, options)
}
