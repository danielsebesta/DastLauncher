package dev.sebesta.dastlauncher.feature.glance

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlin.time.Duration.Companion.minutes

/**
 * Writes when the next event happens, next to its title: a start within half an hour reads relatively ("in 25
 * minutes"), an event already running reads as its time range, and anything later reads as its start time.
 *
 * The words come from string resources, so the Czech plurals ("za 1 minutu", "za 2 minuty", "za 5 minut") follow
 * the locale; the times themselves come from [GlanceTimeText], which follows the device's 12- or 24-hour setting.
 */
internal class CalendarEventText @Inject constructor(
    @ApplicationContext private val context: Context,
    private val timeText: GlanceTimeText,
) {
    fun whenText(nowMillis: Long, beginMillis: Long, endMillis: Long): String = when {
        beginMillis <= nowMillis && endMillis <= beginMillis -> timeText.clockText(beginMillis)

        beginMillis <= nowMillis -> context.getString(
            R.string.glance_slot_event_range,
            timeText.clockText(beginMillis),
            timeText.clockText(endMillis),
        )

        beginMillis - nowMillis > RELATIVE_WINDOW.inWholeMilliseconds -> timeText.clockText(beginMillis)

        beginMillis - nowMillis < MINUTE_MS -> context.getString(R.string.glance_slot_event_starting_now)

        else -> relativeMinutes(beginMillis - nowMillis)
    }

    private fun relativeMinutes(untilStart: Long): String {
        val minutesLeft = (untilStart + MINUTE_MS - 1) / MINUTE_MS
        return context.resources.getQuantityString(
            R.plurals.glance_slot_event_in_minutes,
            minutesLeft.toInt(),
            minutesLeft,
        )
    }

    private companion object {
        val RELATIVE_WINDOW = 30.minutes
        const val MINUTE_MS = 60_000L
    }
}
