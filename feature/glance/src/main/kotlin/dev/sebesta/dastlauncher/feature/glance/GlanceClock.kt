package dev.sebesta.dastlauncher.feature.glance

import kotlinx.coroutines.flow.Flow

/**
 * The wall clock behind the header, and how it reads.
 *
 * [changes] emits whenever any of the three lines can differ: every minute, on a time, date, time-zone or locale
 * change, on a new next alarm, on a battery change, and on a calendar change.
 *
 * The text methods format on every call, in the user's locale and in the device's 12- or 24-hour format, so a format
 * change needs no restart.
 */
internal interface GlanceClock {
    val changes: Flow<Unit>

    fun nowMillis(): Long

    /** The time of day without seconds, for the clock line. */
    fun clockText(millis: Long): String

    /** The date as the user's locale writes it, for the date line. */
    fun dateText(millis: Long): String

    /** The date in digits alone, in the locale's own order, for the dot matrix's date line. */
    fun dateDotsText(millis: Long): String

    /** A time of day written as the clock line writes it, for the alarm in the slot. */
    fun timeText(millis: Long): String
}
