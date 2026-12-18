package dev.sebesta.dastlauncher.feature.widgets.pin

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.os.Bundle
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetProfiles
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacementStore
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostGateway
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AndroidWidgetPinRequests @Inject constructor(
    @ApplicationContext private val context: Context,
    private val host: WidgetHostGateway,
    private val store: WidgetPlacementStore,
    private val profiles: WidgetProfiles,
) : WidgetPinRequests {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)

    override fun read(intent: Intent): PinnedWidgetRequest? {
        val request = try {
            launcherApps.getPinItemRequest(intent)
        } catch (_: RuntimeException) {
            null
        } ?: return null
        if (!request.isValid) return null
        if (request.requestType != LauncherApps.PinItemRequest.REQUEST_TYPE_APPWIDGET) return null
        val info = try {
            request.getAppWidgetProviderInfo(context)
        } catch (_: RuntimeException) {
            null
        } ?: return null
        // Fail closed: an unreadable profile is not the personal profile. Guessing personal here could
        // show and bind a Private Space widget under the wrong profile (spec rule 29).
        val profile = runCatching { info.profile }.getOrNull() ?: return null
        if (profiles.kindOf(profile) == WidgetProfileKind.PrivateSpace) return null
        return runCatching {
            PlatformPinnedWidgetRequest(
                info = info,
                profile = profile,
                acceptor = AndroidWidgetPinAcceptor(request),
                profiles = profiles,
                host = host,
                store = store,
                context = context,
            )
        }.getOrNull()
    }
}

private class AndroidWidgetPinAcceptor(
    private val request: LauncherApps.PinItemRequest,
) : WidgetPinAcceptor {
    override fun isValid(): Boolean = request.isValid

    override fun accept(appWidgetId: Int): Boolean = try {
        request.accept(Bundle().apply { putInt(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId) })
    } catch (_: RuntimeException) {
        false
    }
}
