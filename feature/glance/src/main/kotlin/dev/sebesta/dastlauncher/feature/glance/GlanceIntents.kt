package dev.sebesta.dastlauncher.feature.glance

import android.content.ComponentName
import android.content.Intent
import android.provider.AlarmClock
import android.provider.CalendarContract
import javax.inject.Inject

/**
 * The intents a header tap starts, each list in the order it is tried: the bound app, then the system app,
 * then the loosest screen that app still answers (glance spec 2.2). The system targets are intents the
 * package manager resolves — alarms and timers for the clock, the calendar provider's day view and the
 * calendar category for the date — so no package is hard-coded and no package visibility beyond the manifest's
 * targeted `<queries>` is needed.
 */
internal class GlanceIntents @Inject constructor() {
    /**
     * The intents for one configured tap action. Actions the home surface owns ([GlanceTapAction.OpenSearch],
     * [GlanceTapAction.LockScreen], [GlanceTapAction.Nothing]) start nothing here.
     */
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

    /** One calendar occurrence, at its own time, in the calendar app that owns the event. */
    fun event(event: GlanceSlot.CalendarEvent): List<Intent> =
        candidates(eventIntent(event), calendarApp())

    fun battery(): List<Intent> = listOf(Intent(Intent.ACTION_POWER_USAGE_SUMMARY))

    private fun candidates(vararg intents: Intent?): List<Intent> = intents.filterNotNull()

    /** The chosen entry point; a clock app that does not answer the alarms screen usually still answers timers. */
    private fun alarms() = Intent(AlarmClock.ACTION_SHOW_ALARMS)

    private fun boundActivity(app: GlanceTapAction.OpenApp): Intent? = app.activityName?.let { activity ->
        Intent(Intent.ACTION_MAIN).setComponent(ComponentName(app.packageName, activity))
    }

    private fun boundLauncher(app: GlanceTapAction.OpenApp): Intent =
        Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(app.packageName)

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
