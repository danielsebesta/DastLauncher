package dev.sebesta.dastlauncher.feature.glance

import kotlinx.coroutines.flow.Flow

/**
 * The calendar events the header's slot reads, from the personal profile only (glance spec 2.4).
 *
 * Nothing is read unless `READ_CALENDAR` is granted; the platform implementation asks again on every call, so taking
 * the permission away in the system settings stops the reads at once.
 */
internal interface NextCalendarSource {
    /** The occurrences overlapping `[fromMillis, untilMillis]`, in no particular order. */
    fun upcoming(fromMillis: Long, untilMillis: Long): List<CalendarEventSnapshot>

    /**
     * Emits when a later [upcoming] call may answer differently, so a collector can read the slot again. Sources that
     * answer synchronously emit nothing.
     */
    val changes: Flow<Unit>
}

/**
 * One calendar occurrence as the slot needs it.
 *
 * @property eventId the event the occurrence belongs to, for the tap that opens it.
 * @property beginMillis when this occurrence starts.
 * @property endMillis when this occurrence ends.
 * @property allDay true for an all-day occurrence, which the slot does not show.
 * @property cancelled true when the event was cancelled.
 * @property declined true when the user declined this event.
 */
internal data class CalendarEventSnapshot(
    val eventId: Long,
    val title: String,
    val beginMillis: Long,
    val endMillis: Long,
    val allDay: Boolean,
    val cancelled: Boolean = false,
    val declined: Boolean = false,
) {
    /** An event title is the user's content, so only its length is printed, never the title itself. */
    override fun toString(): String =
        "CalendarEventSnapshot(eventId=$eventId, titleChars=${title.length}, beginMillis=$beginMillis, " +
            "endMillis=$endMillis, allDay=$allDay, cancelled=$cancelled, declined=$declined)"
}
