package dev.sebesta.dastlauncher.feature.glance

import kotlinx.coroutines.flow.Flow

internal interface NextCalendarSource {
    fun upcoming(fromMillis: Long, untilMillis: Long): List<CalendarEventSnapshot>

    val changes: Flow<Unit>
}

internal data class CalendarEventSnapshot(
    val eventId: Long,
    val title: String,
    val beginMillis: Long,
    val endMillis: Long,
    val allDay: Boolean,
    val cancelled: Boolean = false,
    val declined: Boolean = false,
) {
    override fun toString(): String =
        "CalendarEventSnapshot(eventId=$eventId, titleChars=${title.length}, beginMillis=$beginMillis, " +
            "endMillis=$endMillis, allDay=$allDay, cancelled=$cancelled, declined=$declined)"
}
