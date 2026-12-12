package dev.sebesta.dastlauncher.feature.glance

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.CalendarContract
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

/**
 * The device's own clock: the wall time, the text [GlanceTimeText] writes for it, and the broadcasts and calendar
 * changes that mean any of the header's three lines may have changed.
 */
internal class SystemGlanceClock @Inject constructor(
    @ApplicationContext private val context: Context,
    private val text: GlanceTimeText,
) : GlanceClock {
    override val changes: Flow<Unit> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                trySend(Unit)
            }
        }
        register(receiver)
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                trySend(Unit)
            }
        }
        val watchesCalendar = watchCalendar(observer)
        awaitClose {
            context.unregisterReceiver(receiver)
            if (watchesCalendar) context.contentResolver.unregisterContentObserver(observer)
        }
    }

    override fun nowMillis(): Long = System.currentTimeMillis()

    override fun clockText(millis: Long): String = text.clockText(millis)

    override fun dateText(millis: Long): String = text.dateText(millis)

    override fun timeText(millis: Long): String = text.clockText(millis)

    /**
     * Observing the calendar provider needs `READ_CALENDAR`; without it the provider throws and the launcher would
     * crash on start, so the observer is only registered once the permission is granted.
     */
    private fun watchCalendar(observer: ContentObserver): Boolean {
        val granted = context.checkSelfPermission(CalendarAccess.PERMISSION) == PackageManager.PERMISSION_GRANTED
        if (!granted) return false
        return try {
            context.contentResolver.registerContentObserver(CalendarContract.Events.CONTENT_URI, true, observer)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun register(receiver: BroadcastReceiver) {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_LOCALE_CHANGED)
            addAction(AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED)
            addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
            addAction(Intent.ACTION_BATTERY_CHANGED)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(receiver, filter)
        }
    }
}
