package dev.sebesta.dastlauncher.feature.glance

import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import javax.inject.Inject

/**
 * Reads the personal profile's calendar occurrences from [CalendarContract.Instances] (glance spec 2.4).
 *
 * The default Instances URI is the personal profile; the enterprise URIs are never used. Only calendars the user
 * left visible contribute. Nothing is queried without `READ_CALENDAR`, and a provider that refuses the query reads
 * as no events rather than an error on Home.
 */
internal class PlatformNextCalendarSource @Inject constructor(
    @ApplicationContext private val context: Context,
) : NextCalendarSource {
    /** Answers synchronously, so there is never a later answer to announce. */
    override val changes: Flow<Unit> = emptyFlow()

    override fun upcoming(fromMillis: Long, untilMillis: Long): List<CalendarEventSnapshot> {
        if (context.checkSelfPermission(CalendarAccess.PERMISSION) != PackageManager.PERMISSION_GRANTED) {
            return emptyList()
        }
        // The permission check above is a snapshot: revoking it, a provider that refuses the query or a provider that
        // dropped a column all throw here, and the header reads this on every tick, so nothing may escape.
        return runCatching { read(fromMillis, untilMillis) }.getOrDefault(emptyList())
    }

    private fun read(fromMillis: Long, untilMillis: Long): List<CalendarEventSnapshot> {
        val visibleCalendars = visibleCalendarIds()
        val events = ArrayList<CalendarEventSnapshot>()
        val resolver = context.contentResolver
        CalendarContract.Instances.query(resolver, PROJECTION, fromMillis, untilMillis)?.use { cursor ->
            val eventIdColumn = cursor.getColumnIndexOrThrow(CalendarContract.Instances.EVENT_ID)
            val calendarIdColumn = cursor.getColumnIndexOrThrow(CalendarContract.Instances.CALENDAR_ID)
            val titleColumn = cursor.getColumnIndexOrThrow(CalendarContract.Instances.TITLE)
            val beginColumn = cursor.getColumnIndexOrThrow(CalendarContract.Instances.BEGIN)
            val endColumn = cursor.getColumnIndexOrThrow(CalendarContract.Instances.END)
            val allDayColumn = cursor.getColumnIndexOrThrow(CalendarContract.Instances.ALL_DAY)
            val statusColumn = cursor.getColumnIndexOrThrow(CalendarContract.Instances.STATUS)
            val selfStatusColumn = cursor.getColumnIndexOrThrow(CalendarContract.Instances.SELF_ATTENDEE_STATUS)
            while (cursor.moveToNext()) {
                val title = cursor.getString(titleColumn)?.takeIf { it.isNotBlank() }
                if (cursor.getLong(calendarIdColumn) in visibleCalendars && title != null) {
                    events += CalendarEventSnapshot(
                        eventId = cursor.getLong(eventIdColumn),
                        title = title,
                        beginMillis = cursor.getLong(beginColumn),
                        endMillis = cursor.getLong(endColumn),
                        allDay = cursor.getInt(allDayColumn) == 1,
                        cancelled = cursor.getInt(statusColumn) == CalendarContract.Events.STATUS_CANCELED,
                        declined =
                        cursor.getInt(selfStatusColumn) == CalendarContract.Attendees.ATTENDEE_STATUS_DECLINED,
                    )
                }
            }
        }
        return events
    }

    /** The calendars marked visible; an empty set means none are, so no event is read. */
    private fun visibleCalendarIds(): Set<Long> {
        val ids = HashSet<Long>()
        val projection = arrayOf(CalendarContract.Calendars._ID)
        val selection = "${CalendarContract.Calendars.VISIBLE} = 1"
        context.contentResolver.query(CalendarContract.Calendars.CONTENT_URI, projection, selection, null, null)
            ?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(CalendarContract.Calendars._ID)
                while (cursor.moveToNext()) ids += cursor.getLong(idColumn)
            }
        return ids
    }

    private companion object {
        val PROJECTION = arrayOf(
            CalendarContract.Instances.EVENT_ID,
            CalendarContract.Instances.CALENDAR_ID,
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.END,
            CalendarContract.Instances.ALL_DAY,
            CalendarContract.Instances.STATUS,
            CalendarContract.Instances.SELF_ATTENDEE_STATUS,
        )
    }
}
