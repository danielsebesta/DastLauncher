package dev.sebesta.dastlauncher.feature.glance

import android.content.ComponentName
import android.content.Intent
import android.provider.AlarmClock
import android.provider.CalendarContract
import javax.inject.Inject

internal class GlanceIntents @Inject constructor() {
    fun tap(action: GlanceTapAction, nowMillis: Long): List<Intent> = when (action) {
        GlanceTapAction.OpenClockApp ->
            candidates(alarms(), Intent(AlarmClock.ACTION_SHOW_TIMERS))

        GlanceTapAction.OpenCalendar -> candidates(atToday(nowMillis), calendarApp())

        is GlanceTapAction.OpenApp -> candidates(boundActivity(action), boundLauncher(action))

        GlanceTapAction.Nothing,
        GlanceTapAction.OpenSearch,
        GlanceTapAction.LockScreen,
        -> emptyList()
    }

    fun alarm(): List<Intent> = listOf(alarms())

    fun event(event: GlanceSlot.CalendarEvent): List<Intent> =
        candidates(eventIntent(event), calendarApp())

    fun battery(): List<Intent> = listOf(Intent(Intent.ACTION_POWER_USAGE_SUMMARY))

    private fun candidates(vararg intents: Intent?): List<Intent> = intents.filterNotNull()

    private fun alarms() = Intent(AlarmClock.ACTION_SHOW_ALARMS)

    private fun boundActivity(app: GlanceTapAction.OpenApp): Intent? = app.activityName?.let { activity ->
        Intent(Intent.ACTION_MAIN).setComponent(ComponentName(app.packageName, activity))
    }

    private fun boundLauncher(app: GlanceTapAction.OpenApp): Intent =
        Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(app.packageName)

    private fun eventIntent(event: GlanceSlot.CalendarEvent): Intent {
        val uri = CalendarContract.Events.CONTENT_URI.buildUpon().appendPath(event.eventId.toString()).build()
        return Intent(Intent.ACTION_VIEW, uri)
            .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, event.beginMillis)
            .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, event.endMillis)
            .putExtra(CalendarContract.EXTRA_EVENT_ID, event.eventId)
    }

    private fun atToday(millis: Long): Intent = Intent(
        Intent.ACTION_VIEW,
        CalendarContract.CONTENT_URI.buildUpon().appendPath(TIME_PATH).appendPath(millis.toString()).build(),
    )

    private fun calendarApp() = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALENDAR)

    private companion object {
        const val TIME_PATH = "time"
    }
}
