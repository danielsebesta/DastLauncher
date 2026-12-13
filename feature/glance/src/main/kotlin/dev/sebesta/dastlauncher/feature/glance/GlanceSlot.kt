package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.runtime.Immutable

/**
 * The one contextual item the header shows below the date (glance spec 2.3). An imminent calendar event ranks
 * first, then the alarm and the battery, then a later calendar event, and last the prompt that asks for the
 * calendar permission.
 */
@Immutable
sealed interface GlanceSlot {
    /**
     * The next timed calendar event, with its start already written the way the header shows it.
     *
     * @property beginMillis when this occurrence starts, for opening it.
     * @property endMillis when this occurrence ends, for opening it.
     * @property eventId the event the occurrence belongs to, for opening it.
     */
    @Immutable
    data class CalendarEvent(
        val title: String,
        val timeText: String,
        val beginMillis: Long,
        val endMillis: Long,
        val eventId: Long,
    ) : GlanceSlot {
        /** An event title is the user's content, so only its length is printed, never the title itself. */
        override fun toString(): String =
            "CalendarEvent(titleChars=${title.length}, timeText=$timeText, beginMillis=$beginMillis, " +
                "endMillis=$endMillis, eventId=$eventId)"
    }

    /** The prompt that asks for `READ_CALENDAR`, shown while the permission is missing and not dismissed. */
    @Immutable
    data object CalendarPrompt : GlanceSlot

    /** The next alarm, already written the way the device writes a time. */
    @Immutable
    data class Alarm(val time: String) : GlanceSlot

    /** The battery, shown while it asks for attention, while charging, or always when mode is Always. */
    @Immutable
    data class Battery(val percent: Int, val kind: Kind) : GlanceSlot {
        /** Which battery message the slot shows. [Percent] is the calm Always-mode reading. */
        enum class Kind { Charging, Low, Saver, Percent }
    }
}
