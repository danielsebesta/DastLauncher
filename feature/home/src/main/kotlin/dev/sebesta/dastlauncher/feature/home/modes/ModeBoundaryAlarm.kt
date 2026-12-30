package dev.sebesta.dastlauncher.feature.home.modes

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeTriggers
import java.time.LocalDateTime
import java.time.ZoneId

object ModeBoundaryAlarm {
    const val ACTION: String = "dev.sebesta.dastlauncher.action.MODE_BOUNDARY"

    fun reschedule(context: Context, modes: List<LauncherMode>, now: LocalDateTime = LocalDateTime.now()) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val pending = pendingIntent(context)
        val minutes = ModeTriggers.minutesUntilNextBoundary(
            modes = modes,
            day = now.dayOfWeek.value,
            minute = now.hour * MINUTES_PER_HOUR + now.minute,
        )
        if (minutes == null) {
            alarmManager.cancel(pending)
            return
        }
        val triggerAt = now.plusMinutes(minutes.toLong())
            .withSecond(0)
            .withNano(0)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
    }

    fun cancel(context: Context) {
        context.getSystemService(AlarmManager::class.java)?.cancel(pendingIntent(context))
    }

    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, ModeBoundaryReceiver::class.java).setAction(ACTION)
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getBroadcast(context, REQUEST_CODE, intent, flags)
    }

    private const val REQUEST_CODE: Int = 0x4D4F44
    private const val MINUTES_PER_HOUR: Int = 60
}
