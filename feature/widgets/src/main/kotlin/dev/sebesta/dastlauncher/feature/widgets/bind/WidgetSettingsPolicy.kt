package dev.sebesta.dastlauncher.feature.widgets.bind

import android.appwidget.AppWidgetProviderInfo

/** Whether "Widget settings" is offered: shown when the provider declares a configure activity, hidden otherwise. */
internal object WidgetSettingsPolicy {
    fun hasSettings(info: AppWidgetProviderInfo?): Boolean = info?.configure != null
}
