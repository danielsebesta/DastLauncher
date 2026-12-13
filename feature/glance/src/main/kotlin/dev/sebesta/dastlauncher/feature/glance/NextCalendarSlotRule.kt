package dev.sebesta.dastlauncher.feature.glance

import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

/**
 * The next timed calendar event, in one of its two places in the slot's priority order (glance spec 2.3): an
 * imminent or running event outranks the alarm, a later one does not.
 *
 * All-day, cancelled and declined occurrences never show, and nothing is read while `READ_CALENDAR` is missing, so
 * the slot simply stays hidden until the user grants the permission from the header's prompt.
 */
internal class NextCalendarSlotRule(
    private val source: NextCalendarSource,
    private val access: CalendarAccess,
    private val text: CalendarEventText,
    private val window: Window,
    private val preferences: GlancePreferences,
) : GlanceSlotRule {
    /** Which slice of the next 24 hours this rule answers for. */
    internal enum class Window {
        /** Running now, or starting within 30 minutes: the top of the slot's priority order. */
        Imminent,

        /** Starting later today or tomorrow morning, after the alarm and the battery: within 24 hours. */
        Later,
    }

    override fun slotAt(nowMillis: Long): GlanceSlot? {
        if (!preferences.nextEvent || !access.granted) return null
        val imminentDeadline = nowMillis + IMMINENT_LEAD.inWholeMilliseconds
        val laterDeadline = nowMillis + WINDOW.inWholeMilliseconds
        val next = source.upcoming(nowMillis, laterDeadline)
            .filter { event ->
                !event.allDay &&
                    !event.cancelled &&
                    !event.declined &&
                    event.title.isNotBlank() &&
                    event.endMillis > event.beginMillis &&
                    event.endMillis > nowMillis
            }
            .filter { event ->
                when (window) {
                    Window.Imminent -> event.beginMillis <= imminentDeadline
                    Window.Later -> event.beginMillis > imminentDeadline && event.beginMillis <= laterDeadline
                }
            }
            .minWithOrNull(
                compareBy<CalendarEventSnapshot> {
                    it.beginMillis
                }.thenBy { it.title }.thenBy { it.eventId },
            )
            ?: return null
        return GlanceSlot.CalendarEvent(
            title = next.title,
            timeText = text.whenText(nowMillis, next.beginMillis, next.endMillis),
            beginMillis = next.beginMillis,
            endMillis = next.endMillis,
            eventId = next.eventId,
        )
    }

    private companion object {
        val IMMINENT_LEAD = 30.minutes
        val WINDOW = 24.hours
    }
}
