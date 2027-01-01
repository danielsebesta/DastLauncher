package dev.sebesta.dastlauncher.feature.widgets

import android.app.Activity
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetProviderInfo
import android.os.Bundle
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostGateway
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeWidgetHostGateway(
    override val providerChanges: MutableStateFlow<Int> = MutableStateFlow(0),
    private val view: () -> AppWidgetHostView = { error("Views are not created in these tests") },
) : WidgetHostGateway {
    private val ids = linkedSetOf<Int>()
    private var nextId = 1

    var listening = false
        private set
    val configureLaunches = mutableListOf<Int>()

    fun hold(appWidgetId: Int) {
        ids += appWidgetId
    }

    override fun startListening() {
        listening = true
    }

    override fun stopListening() {
        listening = false
    }

    override fun allocateAppWidgetId(): Int = nextId++.also { ids += it }

    override fun deleteAppWidgetId(appWidgetId: Int) {
        ids -= appWidgetId
    }

    override fun getAppWidgetIds(): Set<Int> = ids.toSet()

    override fun createView(appWidgetId: Int, info: AppWidgetProviderInfo): AppWidgetHostView = view()

    override fun startConfigureActivity(activity: Activity, appWidgetId: Int, requestCode: Int, options: Bundle?) {
        configureLaunches += appWidgetId
    }
}
