package dev.sebesta.dastlauncher.feature.glance

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import javax.inject.Inject

internal class GlanceIntents @Inject constructor() {
    fun tap(action: GlanceTapAction, fallback: GlanceTapAction, nowMillis: Long): List<Intent> = when (action) {
        GlanceTapAction.OpenClockApp -> listOf(showAlarmsIntent(), showTimersIntent())

        GlanceTapAction.OpenCalendar -> listOf(calendarAtIntent(nowMillis), calendarAppIntent())

        is GlanceTapAction.OpenApp ->
            listOfNotNull(boundActivityIntent(action), boundLauncherIntent(action)) + defaultFor(fallback, nowMillis)

        GlanceTapAction.Nothing,
        GlanceTapAction.OpenSearch,
        GlanceTapAction.LockScreen,
        -> emptyList()
    }

    fun alarm(): List<Intent> = listOf(showAlarmsIntent())

    fun event(event: GlanceSlot.CalendarEvent): List<Intent> =
        listOf(calendarEventIntent(event), calendarAtIntent(event.beginMillis), calendarAppIntent())

    fun weather(): List<Intent> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        listOf(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_WEATHER))
    } else {
        emptyList()
    }

    fun battery(): List<Intent> = listOf(
        Intent(Intent.ACTION_POWER_USAGE_SUMMARY),
        Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS),
        Intent(Settings.ACTION_SETTINGS),
    )

    fun bluetooth(): List<Intent> = listOf(
        Intent(Settings.ACTION_BLUETOOTH_SETTINGS),
        Intent(Settings.ACTION_SETTINGS),
    )

    fun appInfo(packageName: String): List<Intent> = listOf(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)),
        Intent(Settings.ACTION_SETTINGS),
    )

    fun doNotDisturb(): List<Intent> = listOf(
        Intent(ZEN_MODE_SETTINGS),
        Intent(Settings.ACTION_SOUND_SETTINGS),
        Intent(Settings.ACTION_SETTINGS),
    )

    fun healthConnect(): List<Intent> = listOf(Intent(HEALTH_CONNECT_HOME), Intent(Settings.ACTION_SETTINGS))

    fun healthConnectAccess(packageName: String): List<Intent> = listOf(
        Intent(HEALTH_CONNECT_ACCESS).putExtra(Intent.EXTRA_PACKAGE_NAME, packageName),
        Intent(HEALTH_CONNECT_HOME),
    ) + appInfo(packageName)

    private fun defaultFor(fallback: GlanceTapAction, nowMillis: Long): List<Intent> =
        if (fallback is GlanceTapAction.OpenApp) emptyList() else tap(fallback, fallback, nowMillis)

    private companion object {
        const val ZEN_MODE_SETTINGS = "android.settings.ZEN_MODE_SETTINGS"
        const val HEALTH_CONNECT_HOME = "android.health.connect.action.HEALTH_HOME_SETTINGS"
        const val HEALTH_CONNECT_ACCESS = "android.health.connect.action.MANAGE_HEALTH_PERMISSIONS"
    }
}
