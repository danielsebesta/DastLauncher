package dev.sebesta.dastlauncher.feature.glance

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
