package dev.sebesta.dastlauncher.feature.glance

import android.app.ActivityOptions
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class AndroidGlanceLauncher @Inject constructor(
    @ApplicationContext private val context: Context,
    private val intents: GlanceIntents,
) : GlanceLauncher {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    override fun openTap(action: GlanceTapAction, fallback: GlanceTapAction, nowMillis: Long) =
        start(intents.tap(action, fallback, nowMillis))

    override fun openSlot(slot: GlanceSlot) {
        when (slot) {
            is GlanceSlot.CalendarEvent -> start(intents.event(slot))
            GlanceSlot.CalendarPrompt -> Unit
            is GlanceSlot.Alarm -> openAlarm()
            is GlanceSlot.Battery -> openBattery()
        }
    }

    override fun openBattery() = start(intents.battery())

    override fun openBluetooth() = start(intents.bluetooth())

    override fun openOwnAppInfo() = start(intents.appInfo(context.packageName))

    override fun openDoNotDisturb() = start(intents.doNotDisturb())

    override fun openWeather(packageName: String?) = start(
        listOfNotNull(packageName?.let(context.packageManager::getLaunchIntentForPackage)) +
            intents.weather() +
            KNOWN_WEATHER_PACKAGES.mapNotNull(context.packageManager::getLaunchIntentForPackage),
    )

    override fun openSteps(sourcePackage: String?) {
        val sourceApp = sourcePackage?.let(context.packageManager::getLaunchIntentForPackage)
        start(listOfNotNull(sourceApp) + intents.healthConnect())
    }

    override fun openStepsAccess() = start(intents.healthConnectAccess(context.packageName))

    private fun openAlarm() {
        val show = alarmManager?.nextAlarmClock?.showIntent
        if (show != null && show.show(context)) return
        start(intents.alarm())
    }

    private fun start(candidates: List<Intent>) {
        for (intent in candidates) {
            if (intent.started(context)) return
        }
    }
}

private val KNOWN_WEATHER_PACKAGES = listOf("org.breezyweather", "com.ominous.quickweather")

private fun Intent.started(context: Context): Boolean = try {
    context.startActivity(Intent(this).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    true
} catch (_: ActivityNotFoundException) {
    false
} catch (_: SecurityException) {
    false
}

private fun PendingIntent.show(context: Context): Boolean = try {
    send(context, 0, null, null, null, null, visibleSenderOptions())
    true
} catch (_: PendingIntent.CanceledException) {
    false
} catch (_: SecurityException) {
    false
}

@Suppress("DEPRECATION")
private fun visibleSenderOptions(): Bundle? = when {
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA -> ActivityOptions.makeBasic()
        .setPendingIntentBackgroundActivityStartMode(
            ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOW_IF_VISIBLE,
        )
        .toBundle()

    Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> ActivityOptions.makeBasic()
        .setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED)
        .toBundle()

    else -> null
}
