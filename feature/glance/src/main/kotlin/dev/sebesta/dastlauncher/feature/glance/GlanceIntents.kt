package dev.sebesta.dastlauncher.feature.glance

import android.content.ComponentName
import android.content.Intent
import android.provider.AlarmClock
import android.provider.CalendarContract
import javax.inject.Inject

/**
 * The intents a header tap starts, each list in the order it is tried: the app the user bound, then the system app,
 * then the loosest screen that app still answers (glance spec 2.2).
 */
internal class GlanceIntents @Inject constructor(
    private val preferences: GlancePreferences,
) {
    /** The clock, at its alarms or in the clock app the device has. A clock app that does not answer the alarms
     * screen usually still answers the timers one. */
    fun clock(): List<Intent> =
        candidates(bound(preferences.clockTapTarget), alarms(), Intent(AlarmClock.ACTION_SHOW_TIMERS))

    /** The calendar, on today's day when the provider accepts it. */
    fun calendar(nowMillis: Long): List<Intent> =
        candidates(bound(preferences.dateTapTarget), atToday(nowMillis), calendarApp())

    fun alarm(): List<Intent> = listOf(alarms())

    /** One calendar occurrence, at its own time, in the calendar app that owns the event. */
    fun event(event: GlanceSlot.CalendarEvent): List<Intent> =
        candidates(eventIntent(event), calendarApp())

    fun battery(): List<Intent> = listOf(Intent(Intent.ACTION_POWER_USAGE_SUMMARY))

    private fun candidates(vararg intents: Intent?): List<Intent> = intents.filterNotNull()

    private fun bound(target: GlanceTapTarget): Intent? {
        val packageName = target.packageName ?: return null
        val className = target.className
            ?: return Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(packageName)
        return Intent(Intent.ACTION_MAIN).setComponent(ComponentName(packageName, className))
    }

    private fun alarms() = Intent(AlarmClock.ACTION_SHOW_ALARMS)

    /** The event's own URI with its occurrence's times, which is how the calendar app opens that occurrence. */
    private fun eventIntent(event: GlanceSlot.CalendarEvent): Intent {
        val uri = CalendarContract.Events.CONTENT_URI.buildUpon().appendPath(event.eventId.toString()).build()
        return Intent(Intent.ACTION_VIEW, uri)
            .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, event.beginMillis)
            .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, event.endMillis)
            .putExtra(CalendarContract.EXTRA_EVENT_ID, event.eventId)
    }

    /** The calendar provider's time URI opens the calendar on that day, not merely at its front screen. */
    private fun atToday(millis: Long): Intent = Intent(
        Intent.ACTION_VIEW,
        CalendarContract.CONTENT_URI.buildUpon().appendPath(TIME_PATH).appendPath(millis.toString()).build(),
    )

    private fun calendarApp() = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALENDAR)

    private companion object {
        const val TIME_PATH = "time"
    }
}
