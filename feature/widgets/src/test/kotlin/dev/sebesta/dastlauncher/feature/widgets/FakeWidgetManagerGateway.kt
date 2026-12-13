package dev.sebesta.dastlauncher.feature.widgets

import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.os.Bundle
import android.os.UserHandle
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetManagerGateway

internal class FakeWidgetManagerGateway : WidgetManagerGateway {
    var bindAllowed = true
    val boundOptions = mutableListOf<Bundle?>()
    val infos = mutableMapOf<Int, AppWidgetProviderInfo>()
    private val bindable = mutableMapOf<ComponentName, AppWidgetProviderInfo>()

    fun offer(info: AppWidgetProviderInfo) {
        bindable[info.provider] = info
    }

    /** What the system does when the user allows the bind dialog. */
    fun allowBind(appWidgetId: Int, provider: ComponentName) {
        infos[appWidgetId] = bindable[provider] ?: providerInfo(provider)
    }

    override fun getInstalledProvidersForProfile(profile: UserHandle): List<AppWidgetProviderInfo> =
        bindable.values.toList()

    override fun getAppWidgetInfo(appWidgetId: Int): AppWidgetProviderInfo? = infos[appWidgetId]

    override fun bindAppWidgetIdIfAllowed(
        appWidgetId: Int,
        profile: UserHandle,
        provider: ComponentName,
        options: Bundle?,
    ): Boolean {
        boundOptions += options
        if (bindAllowed) allowBind(appWidgetId, provider)
        return bindAllowed
    }
}
