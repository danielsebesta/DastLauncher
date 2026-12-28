package dev.sebesta.dastlauncher.feature.glance

import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

internal class NextCalendarSlotRule(
    private val source: NextCalendarSource,
    private val access: CalendarAccess,
    private val text: CalendarEventText,
    private val window: Window,
    private val preferences: GlancePreferences,
) : GlanceSlotRule {
    internal enum class Window {
        Imminent,

        Later,

        AllDay,
    }

    override fun slotAt(nowMillis: Long): GlanceSlot.CalendarEvent? {
        if (!preferences.nextEvent || !access.granted) return null
        val next = candidates(nowMillis)
            .filter { !it.cancelled && !it.declined && it.title.isNotBlank() && it.endMillis > it.beginMillis }
            .minWithOrNull(
                compareBy<CalendarEventSnapshot> {
                    it.beginMillis
                }.thenBy { it.title }.thenBy { it.eventId },
            )
            ?: return null
        return GlanceSlot.CalendarEvent(
            title = next.title,
            timeText = if (next.allDay) null else text.whenText(nowMillis, next.beginMillis, next.endMillis),
            beginMillis = next.beginMillis,
            endMillis = next.endMillis,
            eventId = next.eventId,
        )
    }

    private fun candidates(nowMillis: Long): List<CalendarEventSnapshot> {
        val dayAhead = nowMillis + WINDOW.inWholeMilliseconds
        val imminentDeadline = nowMillis + IMMINENT_LEAD.inWholeMilliseconds
        return when (window) {
            Window.Imminent -> timed(nowMillis, dayAhead).filter { it.beginMillis <= imminentDeadline }

            Window.Later -> timed(nowMillis, dayAhead).filter { it.beginMillis in imminentDeadline + 1..dayAhead }

            Window.AllDay -> source.upcoming(nowMillis - WINDOW.inWholeMilliseconds, dayAhead)
                .filter { it.allDay && it.covers(nowMillis) }
        }
    }

    private fun timed(nowMillis: Long, untilMillis: Long): List<CalendarEventSnapshot> =
        source.upcoming(nowMillis, untilMillis).filter { !it.allDay && it.endMillis > nowMillis }

    private fun CalendarEventSnapshot.covers(nowMillis: Long): Boolean {
        val today = Instant.ofEpochMilli(nowMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        val firstDay = Instant.ofEpochMilli(beginMillis).atZone(ZoneOffset.UTC).toLocalDate()
        val dayAfterLast = Instant.ofEpochMilli(endMillis).atZone(ZoneOffset.UTC).toLocalDate()
        return today >= firstDay && today < dayAfterLast
    }

    private companion object {
        val IMMINENT_LEAD = 30.minutes
        val WINDOW = 24.hours
    }
}
