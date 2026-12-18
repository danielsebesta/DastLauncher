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
        var calendarObserver: ContentObserver? = null

        // READ_CALENDAR can be granted after this flow starts (the header's prompt grants it on return), so the
        // observer is armed lazily: every broadcast retries the registration until it succeeds once.
        fun watchCalendar() {
            if (calendarObserver != null) return
            if (context.checkSelfPermission(CalendarAccess.PERMISSION) != PackageManager.PERMISSION_GRANTED) return
            val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) {
                    trySend(Unit)
                }
            }
            calendarObserver = try {
                context.contentResolver.registerContentObserver(
                    CalendarContract.Events.CONTENT_URI,
                    true,
                    observer,
                )
                observer
            } catch (_: SecurityException) {
                null
            }
        }

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                watchCalendar()
                trySend(Unit)
            }
        }
        register(receiver)
        watchCalendar()
        awaitClose {
            context.unregisterReceiver(receiver)
            calendarObserver?.let {
                runCatching { context.contentResolver.unregisterContentObserver(it) }
            }
        }
    }

    override fun nowMillis(): Long = System.currentTimeMillis()

    override fun clockText(millis: Long): String = text.clockText(millis)

    override fun dateText(millis: Long): String = text.dateText(millis)

    override fun dateDotsText(millis: Long): String = text.dateDotsText(millis)

    override fun timeText(millis: Long): String = text.clockText(millis)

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
