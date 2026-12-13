package dev.sebesta.dastlauncher.feature.widgets.bind

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.os.UserHandle
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AndroidWidgetManagerGateway @Inject constructor(
    @ApplicationContext context: Context,
) : WidgetManagerGateway {
    private val manager = AppWidgetManager.getInstance(context)

    override fun getInstalledProvidersForProfile(profile: UserHandle): List<AppWidgetProviderInfo> =
        manager.getInstalledProvidersForProfile(profile)

    override fun getAppWidgetInfo(appWidgetId: Int): AppWidgetProviderInfo? = manager.getAppWidgetInfo(appWidgetId)

    override fun bindAppWidgetIdIfAllowed(
        appWidgetId: Int,
        profile: UserHandle,
        provider: ComponentName,
        options: Bundle?,
    ): Boolean = manager.bindAppWidgetIdIfAllowed(appWidgetId, profile, provider, options)
}
