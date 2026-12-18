package dev.sebesta.dastlauncher.data.usage

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class DayStartMillisTest {
    private val prague: ZoneId = ZoneId.of("Europe/Prague")

    private fun millis(instant: String): Long = Instant.parse(instant).toEpochMilli()

    @Test
    fun `an afternoon maps to that local midnight`() {
        // 2026-06-15 14:00 in Prague (CEST, UTC+2) starts at 2026-06-14 22:00 UTC.
        assertEquals(millis("2026-06-14T22:00:00Z"), dayStartMillis(millis("2026-06-15T12:00:00Z"), prague))
    }

    @Test
    fun `exactly local midnight is its own day start`() {
        assertEquals(millis("2026-06-14T22:00:00Z"), dayStartMillis(millis("2026-06-14T22:00:00Z"), prague))
    }

    @Test
    fun `a moment just before local midnight belongs to the previous day`() {
        assertEquals(millis("2026-06-13T22:00:00Z"), dayStartMillis(millis("2026-06-14T21:59:59Z"), prague))
    }

    @Test
    fun `the spring forward day starts at the pre-transition offset`() {
        // 2026-03-29 in Prague is 23 hours: midnight CET (UTC+1), clocks jump at 02:00.
        assertEquals(millis("2026-03-28T23:00:00Z"), dayStartMillis(millis("2026-03-29T10:00:00Z"), prague))
        assertEquals(
            23 * MILLIS_PER_HOUR,
            dayStartMillis(millis("2026-03-30T10:00:00Z"), prague) -
                dayStartMillis(millis("2026-03-29T10:00:00Z"), prague),
        )
    }

    @Test
    fun `the fall back day starts at the pre-transition offset`() {
        // 2026-10-25 in Prague is 25 hours: midnight CEST (UTC+2), clocks repeat 02:00-03:00.
        assertEquals(millis("2026-10-24T22:00:00Z"), dayStartMillis(millis("2026-10-25T10:00:00Z"), prague))
        assertEquals(
            25 * MILLIS_PER_HOUR,
            dayStartMillis(millis("2026-10-26T10:00:00Z"), prague) -
                dayStartMillis(millis("2026-10-25T10:00:00Z"), prague),
        )
    }

    @Test
    fun `a skipped local midnight starts at the first valid local time`() {
        // America/Santiago springs forward at midnight on 2026-09-06, so the day starts at 01:00 (UTC-3).
        val santiago = ZoneId.of("America/Santiago")
        assertEquals(millis("2026-09-06T04:00:00Z"), dayStartMillis(millis("2026-09-06T15:00:00Z"), santiago))
    }

    @Test
    fun `UTC midnight is the UTC day boundary`() {
        assertEquals(millis("2026-01-01T00:00:00Z"), dayStartMillis(millis("2026-01-01T23:59:59Z"), ZoneId.of("UTC")))
    }

    private companion object {
        const val MILLIS_PER_HOUR = 3_600_000L
    }
}
