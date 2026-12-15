package dev.sebesta.dastlauncher.feature.glance.summary.digest

import dev.sebesta.dastlauncher.data.settings.SummaryTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime

/** The moment the scheduled summary fires next (notifications spec §2.9, digest). */
class NextSummaryTimeTest {
    private val utc = ZoneOffset.UTC

    @Test
    fun `the first time later today wins`() {
        val next = NextSummaryTime.after(
            Instant.parse("2026-12-12T07:00:00Z"),
            utc,
            listOf(SummaryTime(8, 0), SummaryTime(13, 0), SummaryTime(19, 0)),
        )

        assertEquals(Instant.parse("2026-12-12T08:00:00Z"), next)
    }

    @Test
    fun `a time that has passed moves to tomorrow`() {
        val next = NextSummaryTime.after(
            Instant.parse("2026-12-12T10:00:00Z"),
            utc,
            listOf(SummaryTime(8, 0), SummaryTime(13, 0)),
        )

        assertEquals(Instant.parse("2026-12-12T13:00:00Z"), next)
    }

    @Test
    fun `the last time of the day moves to the first time of the next one`() {
        val next = NextSummaryTime.after(Instant.parse("2026-12-12T21:00:00Z"), utc, listOf(SummaryTime(8, 0)))

        assertEquals(Instant.parse("2026-12-13T08:00:00Z"), next)
    }

    @Test
    fun `a time just after midnight is still found on the other side of it`() {
        val next = NextSummaryTime.after(
            Instant.parse("2026-12-12T23:45:00Z"),
            utc,
            listOf(SummaryTime(0, 15), SummaryTime(23, 30)),
        )

        assertEquals(Instant.parse("2026-12-13T00:15:00Z"), next)
    }

    @Test
    fun `a time later on the same evening wins over one after midnight`() {
        val next = NextSummaryTime.after(
            Instant.parse("2026-12-12T23:00:00Z"),
            utc,
            listOf(SummaryTime(0, 15), SummaryTime(23, 30)),
        )

        assertEquals(Instant.parse("2026-12-12T23:30:00Z"), next)
    }

    @Test
    fun `a schedule without times never fires`() {
        assertNull(NextSummaryTime.after(Instant.parse("2026-12-12T07:00:00Z"), utc, emptyList()))
    }

    @Test
    fun `the zone decides which wall-clock time that is`() {
        val next = NextSummaryTime.after(
            Instant.parse("2026-12-12T23:30:00Z"),
            ZoneOffset.ofHours(2),
            listOf(SummaryTime(2, 0)),
        )

        assertEquals(Instant.parse("2026-12-13T00:00:00Z"), next)
    }

    @Test
    fun `a time the clock skips fires at the moment the clock reaches it`() {
        val prague = ZoneId.of("Europe/Prague")
        val next = NextSummaryTime.after(Instant.parse("2026-03-28T23:00:00Z"), prague, listOf(SummaryTime(2, 30)))

        assertNotNull(next)
        // 02:30 does not exist on 2026-03-29: the clock jumps from 02:00 to 03:00, so the summary follows the clock.
        assertEquals(Instant.parse("2026-03-29T01:30:00Z"), next)
    }

    @Test
    fun `a time the clock repeats fires the first time it occurs`() {
        val prague = ZoneId.of("Europe/Prague")
        val next = NextSummaryTime.after(Instant.parse("2026-10-24T23:00:00Z"), prague, listOf(SummaryTime(2, 30)))

        assertEquals(
            ZonedDateTime.of(LocalDate.parse("2026-10-25"), LocalTime.parse("02:30"), prague).toInstant(),
            next,
        )
        assertEquals(Instant.parse("2026-10-25T00:30:00Z"), next)
    }

    @Test
    fun `the day after the clocks go forward keeps the local time`() {
        val prague = ZoneId.of("Europe/Prague")
        // 2026-03-29 the clock jumps 02:00 -> 03:00; 08:00 local is then 06:00 UTC, not 07:00.
        val next = NextSummaryTime.after(Instant.parse("2026-03-28T20:00:00Z"), prague, listOf(SummaryTime(8, 0)))

        assertEquals(Instant.parse("2026-03-29T06:00:00Z"), next)
    }

    @Test
    fun `the same instant in another zone can fire at another moment`() {
        val now = Instant.parse("2026-12-12T05:00:00Z")
        val times = listOf(SummaryTime(8, 0))

        val utc = NextSummaryTime.after(now, ZoneOffset.UTC, times)
        val auckland = NextSummaryTime.after(now, ZoneId.of("Pacific/Auckland"), times)

        assertEquals(Instant.parse("2026-12-12T08:00:00Z"), utc)
        // 05:00 UTC is 18:00 in Auckland (UTC+13), so 08:00 local is tomorrow there.
        assertEquals(Instant.parse("2026-12-12T19:00:00Z"), auckland)
    }
}
