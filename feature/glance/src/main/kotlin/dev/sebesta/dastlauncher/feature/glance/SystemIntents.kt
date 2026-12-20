package dev.sebesta.dastlauncher.feature.glance

import android.content.ComponentName
import android.content.ContentUris
import android.content.Intent
import android.provider.AlarmClock
import android.provider.CalendarContract

private const val CALENDAR_TIME_PATH = "time"

internal fun showAlarmsIntent() = Intent(AlarmClock.ACTION_SHOW_ALARMS)

internal fun showTimersIntent() = Intent(AlarmClock.ACTION_SHOW_TIMERS)

internal fun boundActivityIntent(app: GlanceTapAction.OpenApp): Intent? = app.activityName?.let { activity ->
    Intent(Intent.ACTION_MAIN).setComponent(ComponentName(app.packageName, activity))
}

internal fun boundLauncherIntent(app: GlanceTapAction.OpenApp): Intent =
    Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(app.packageName)

internal fun calendarEventIntent(event: GlanceSlot.CalendarEvent): Intent =
    Intent(Intent.ACTION_VIEW, ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, event.eventId))
        .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, event.beginMillis)
        .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, event.endMillis)

internal fun calendarAtIntent(millis: Long): Intent = Intent(
    Intent.ACTION_VIEW,
    CalendarContract.CONTENT_URI.buildUpon().appendPath(CALENDAR_TIME_PATH).appendPath(millis.toString()).build(),
)

internal fun calendarAppIntent(): Intent =
    Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR)
