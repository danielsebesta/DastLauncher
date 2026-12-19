package dev.sebesta.dastlauncher.feature.widgets.bind

import android.appwidget.AppWidgetProviderInfo

internal object WidgetSettingsPolicy {
    fun hasSettings(info: AppWidgetProviderInfo?): Boolean = info?.configure != null
}
