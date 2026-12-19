package dev.sebesta.dastlauncher.feature.widgets.host

import android.app.Activity
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetProviderInfo
import android.os.Bundle

interface WidgetHostGateway {
    fun startListening()

    fun stopListening()

    fun allocateAppWidgetId(): Int

    fun deleteAppWidgetId(appWidgetId: Int)

    fun getAppWidgetIds(): Set<Int>

    fun createView(appWidgetId: Int, info: AppWidgetProviderInfo): AppWidgetHostView

    fun startConfigureActivity(activity: Activity, appWidgetId: Int, requestCode: Int, options: Bundle?)
}
