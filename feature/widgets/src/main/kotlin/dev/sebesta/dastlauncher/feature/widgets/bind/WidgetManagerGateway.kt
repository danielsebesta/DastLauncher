package dev.sebesta.dastlauncher.feature.widgets.bind

import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.os.Bundle
import android.os.UserHandle

/** The [android.appwidget.AppWidgetManager] calls DastLauncher makes. */
internal interface WidgetManagerGateway {
    fun getInstalledProvidersForProfile(profile: UserHandle): List<AppWidgetProviderInfo>

    fun getAppWidgetInfo(appWidgetId: Int): AppWidgetProviderInfo?

    fun bindAppWidgetIdIfAllowed(
        appWidgetId: Int,
        profile: UserHandle,
        provider: ComponentName,
        options: Bundle?,
    ): Boolean
}
