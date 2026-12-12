package dev.sebesta.dastlauncher.feature.glance

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Starts the header's tap targets, trying each candidate in turn so a missing app falls back instead of failing.
 *
 * A rebound app that cannot be resolved falls back the same way; the snackbar with a "Choose" action that spec 2.2
 * rule 10 asks for belongs to the settings work that owns the binding.
 */
internal class AndroidGlanceLauncher @Inject constructor(
    @ApplicationContext private val context: Context,
    private val intents: GlanceIntents,
) : GlanceLauncher {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    override fun openClock() = start(intents.clock())

    override fun openCalendar(nowMillis: Long) = start(intents.calendar(nowMillis))

    override fun openSlot(slot: GlanceSlot) {
        when (slot) {
            is GlanceSlot.CalendarEvent -> start(intents.event(slot))
            GlanceSlot.CalendarPrompt -> Unit
            is GlanceSlot.Alarm -> openAlarm()
            is GlanceSlot.Battery -> start(intents.battery())
        }
    }

    private fun openAlarm() {
        val show = alarmManager.nextAlarmClock?.showIntent
        if (show != null && show.show()) return
        start(intents.alarm())
    }

    private fun start(candidates: List<Intent>) {
        for (intent in candidates) {
            val started = try {
                context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                true
            } catch (_: ActivityNotFoundException) {
                false
            } catch (_: SecurityException) {
                false
            }
            if (started) return
        }
    }

    private fun PendingIntent.show(): Boolean = try {
        send()
        true
    } catch (_: PendingIntent.CanceledException) {
        false
    }
}
