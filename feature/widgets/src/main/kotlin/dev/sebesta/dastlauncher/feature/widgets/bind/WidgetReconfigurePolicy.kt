package dev.sebesta.dastlauncher.feature.widgets.bind

import android.appwidget.AppWidgetProviderInfo

internal object WidgetReconfigurePolicy {
    fun canReconfigure(info: AppWidgetProviderInfo?): Boolean = info?.configure != null
}
