package dev.sebesta.dastlauncher.feature.glance.summary.digest

import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import dev.sebesta.dastlauncher.data.settings.SummaryTime
import dev.sebesta.dastlauncher.feature.glance.summary.FakeDigestClock
import dev.sebesta.dastlauncher.feature.glance.summary.FakeSummaryAlarms
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime

/** The one alarm kept in step with the stored schedule. */
class SummarySchedulerTest {
    private val alarms = FakeSummaryAlarms()
    private val clock = FakeDigestClock(ZonedDateTime.of(2026, 12, 12, 7, 0, 0, 0, ZoneOffset.UTC))
    private val scheduler = SummaryScheduler(alarms, clock)

    @Test
    fun `a schedule that is off arms nothing and cancels what there was`() {
        val next = scheduler.arm(SummarySchedule(enabled = false))

        assertNull(next)
        assertNull(alarms.armedAtMillis)
        assertEquals(1, alarms.cancels)
    }

    @Test
    fun `an enabled schedule arms its next time`() {
        val schedule = SummarySchedule(enabled = true, times = listOf(SummaryTime(8, 0), SummaryTime(19, 0)))

        val next = scheduler.arm(schedule)

        assertEquals(Instant.parse("2026-12-12T08:00:00Z"), next)
        assertEquals(next?.toEpochMilli(), alarms.armedAtMillis)
        assertEquals(0, alarms.cancels)
    }

    @Test
    fun `arming again replaces the earlier alarm`() {
        scheduler.arm(SummarySchedule(enabled = true, times = listOf(SummaryTime(8, 0))))
        clock.at = ZonedDateTime.of(2026, 12, 12, 11, 0, 0, 0, ZoneOffset.UTC)
        scheduler.arm(SummarySchedule(enabled = true, times = listOf(SummaryTime(13, 0))))

        assertEquals(Instant.parse("2026-12-12T13:00:00Z").toEpochMilli(), alarms.armedAtMillis)
        assertEquals("one alarm, never two", 0, alarms.cancels)
    }

    @Test
    fun `the next time is read without arming anything`() {
        val next = scheduler.nextFire(SummarySchedule(enabled = true, times = listOf(SummaryTime(19, 0))))

        assertEquals(Instant.parse("2026-12-12T19:00:00Z"), next)
        assertNull(alarms.armedAtMillis)
    }

    @Test
    fun `a schedule that is off has no next time`() {
        assertNull(scheduler.nextFire(SummarySchedule(enabled = false)))
    }

    @Test
    fun `a zone change re-arms at the new zone's wall-clock time`() {
        val schedule = SummarySchedule(enabled = true, times = listOf(SummaryTime(8, 0)))
        scheduler.arm(schedule)
        assertEquals(Instant.parse("2026-12-12T08:00:00Z").toEpochMilli(), alarms.armedAtMillis)

        // The same instant, seen from Auckland (UTC+13 in December): 07:00 UTC is 20:00 there.
        clock.at = clock.at.withZoneSameInstant(ZoneId.of("Pacific/Auckland"))
        scheduler.arm(schedule)

        assertEquals(Instant.parse("2026-12-12T19:00:00Z").toEpochMilli(), alarms.armedAtMillis)
    }

    @Test
    fun `a clock set backwards is read afresh on the next arm`() {
        val schedule = SummarySchedule(enabled = true, times = listOf(SummaryTime(8, 0)))
        clock.at = ZonedDateTime.of(2026, 12, 12, 12, 0, 0, 0, ZoneOffset.UTC)
        scheduler.arm(schedule)
        assertEquals(Instant.parse("2026-12-13T08:00:00Z").toEpochMilli(), alarms.armedAtMillis)

        clock.at = ZonedDateTime.of(2026, 12, 12, 7, 0, 0, 0, ZoneOffset.UTC)
        scheduler.arm(schedule)

        assertEquals(Instant.parse("2026-12-12T08:00:00Z").toEpochMilli(), alarms.armedAtMillis)
    }
}
