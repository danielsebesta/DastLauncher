package dev.sebesta.dastlauncher.feature.widgets.host

import android.app.Activity
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.os.Bundle
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AndroidWidgetHostGateway @Inject constructor(
    @ApplicationContext private val context: Context,
) : WidgetHostGateway {
    private val changes = MutableStateFlow(0)
    private val host = DastAppWidgetHost(context) { changes.update { it + 1 } }

    override val providerChanges: StateFlow<Int> = changes

    override fun startListening() = host.startListening()

    override fun stopListening() = host.stopListening()

    override fun allocateAppWidgetId(): Int = host.allocateAppWidgetId()

    override fun deleteAppWidgetId(appWidgetId: Int) = host.deleteAppWidgetId(appWidgetId)

    override fun getAppWidgetIds(): Set<Int> = host.appWidgetIds.toSet()

    override fun createView(appWidgetId: Int, info: AppWidgetProviderInfo): AppWidgetHostView =
        host.createView(context, appWidgetId, info)

    override fun startConfigureActivity(activity: Activity, appWidgetId: Int, requestCode: Int, options: Bundle?) =
        host.startAppWidgetConfigureActivityForResult(activity, appWidgetId, 0, requestCode, options)
}
