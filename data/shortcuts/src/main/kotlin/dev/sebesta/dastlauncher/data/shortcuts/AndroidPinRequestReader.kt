package dev.sebesta.dastlauncher.data.shortcuts

import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AndroidPinRequestReader @Inject constructor(
    @ApplicationContext private val context: Context,
) : PinRequestReader {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val profiles = PinProfiles(context)
    private val densityDpi = context.resources.displayMetrics.densityDpi

    override fun holdsHomeRole(): Boolean = launcherApps.hasShortcutHostPermission()

    /**
     * Shortcuts only: a widget pin request carries no shortcut, so it is left for the widget host that reads the same
     * intent (widgets spec rule 19) and it answers null here.
     */
    override fun read(intent: Intent): IncomingPinRequest? {
        val request = try {
            launcherApps.getPinItemRequest(intent)
        } catch (_: RuntimeException) {
            null
        } ?: return null
        if (!request.isValid) return null
        if (request.requestType != LauncherApps.PinItemRequest.REQUEST_TYPE_SHORTCUT) return null
        val shortcut = request.shortcutInfo ?: return null
        return ShortcutPinRequest(request, shortcut, launcherApps, densityDpi, profiles)
    }
}
