package dev.sebesta.dastlauncher.feature.widgets.host

import android.app.Activity
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetProviderInfo
import android.os.Bundle

/** The [android.appwidget.AppWidgetHost] calls DastLauncher makes, so logic and tests do not need the platform host. */
interface WidgetHostGateway {
    fun startListening()

    fun stopListening()

    fun allocateAppWidgetId(): Int

    fun deleteAppWidgetId(appWidgetId: Int)

    fun getAppWidgetIds(): Set<Int>

    fun createView(appWidgetId: Int, info: AppWidgetProviderInfo): AppWidgetHostView

    /** Starts the provider's configure screen through the host, which also works across profiles. */
    fun startConfigureActivity(activity: Activity, appWidgetId: Int, requestCode: Int, options: Bundle?)
}
