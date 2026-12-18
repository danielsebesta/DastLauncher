package dev.sebesta.dastlauncher.data.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Summary times and the schedule invariants: sorted, distinct, one to four times, never empty. */
class SummaryScheduleTimesTest {
    @Test
    fun `a summary time formats as HH mm and orders by minutes of day`() {
        assertEquals("08:00", SummaryTime(8, 0).format())
        assertEquals("23:59", SummaryTime(23, 59).format())
        assertEquals(0, SummaryTime(0, 0).minutesOfDay)
        assertEquals(1439, SummaryTime(23, 59).minutesOfDay)
        assertTrue(SummaryTime(8, 0) < SummaryTime(8, 1))
        assertTrue(SummaryTime(9, 0) > SummaryTime(8, 59))
        assertEquals(0, SummaryTime(8, 0).compareTo(SummaryTime(8, 0)))
    }

    @Test
    fun `parse reads H mm and HH mm and round-trips format`() {
        assertEquals(SummaryTime(8, 0), SummaryTime.parse("8:00"))
        assertEquals(SummaryTime(8, 5), SummaryTime.parse("08:05"))
        assertEquals(SummaryTime(23, 59), SummaryTime.parse(" 23:59 "))
        for (time in listOf(SummaryTime(0, 0), SummaryTime(8, 5), SummaryTime(19, 30))) {
            assertEquals(time, SummaryTime.parse(time.format()))
        }
    }

    @Test
    fun `parse refuses anything that is not a time of day`() {
        for (
        text in listOf(
            "",
            "8",
            "8:",
            ":00",
            "8:0",
            "8:000",
            "24:00",
            "23:60",
            "-1:00",
            "8:-1",
            "eight:00",
            "8:00:00",
            "8.00",
        )
        ) {
            assertNull(text, SummaryTime.parse(text))
        }
    }

    @Test
    fun `constructing an out-of-range time is refused`() {
        for ((hour, minute) in listOf(24 to 0, -1 to 0, 0 to 60, 0 to -1)) {
            try {
                SummaryTime(hour, minute)
                fail("SummaryTime($hour, $minute) should be refused")
            } catch (expected: IllegalArgumentException) {
                // The init require is the guard.
            }
        }
    }

    @Test
    fun `the default schedule is off with the three default times`() {
        val schedule = SummarySchedule()

        assertFalse(schedule.enabled)
        assertEquals(listOf(SummaryTime(8, 0), SummaryTime(13, 0), SummaryTime(19, 0)), schedule.times)
        assertTrue(schedule.canAddTime)
    }

    @Test
    fun `adding a time sorts it in and a duplicate changes nothing`() {
        val schedule = SummarySchedule(enabled = true)

        assertEquals(
            listOf(SummaryTime(7, 30), SummaryTime(8, 0), SummaryTime(13, 0), SummaryTime(19, 0)),
            schedule.withTime(SummaryTime(7, 30)).times,
        )
        assertEquals(schedule.times, schedule.withTime(SummaryTime(13, 0)).times)
        assertTrue(schedule.withTime(SummaryTime(7, 30)).enabled)
    }

    @Test
    fun `a fifth time is refused`() {
        val full = SummarySchedule().withTime(SummaryTime(21, 0))

        assertEquals(SummarySchedule.MAX_TIMES, full.times.size)
        assertFalse(full.canAddTime)
        assertEquals(full.times, full.withTime(SummaryTime(22, 0)).times)
    }

    @Test
    fun `removing a time keeps at least one`() {
        val schedule = SummarySchedule(times = listOf(SummaryTime(8, 0), SummaryTime(19, 0)))

        assertEquals(listOf(SummaryTime(19, 0)), schedule.withoutTime(SummaryTime(8, 0)).times)
        val single = SummarySchedule(times = listOf(SummaryTime(8, 0)))
        assertEquals(single, single.withoutTime(SummaryTime(8, 0)))
        assertEquals(schedule.times, schedule.withoutTime(SummaryTime(12, 0)).times)
    }

    @Test
    fun `replacing a time onto another merges them`() {
        val schedule = SummarySchedule()

        assertEquals(
            listOf(SummaryTime(8, 0), SummaryTime(13, 0)),
            schedule.withTimeReplaced(SummaryTime(19, 0), SummaryTime(13, 0)).times,
        )
        assertEquals(
            listOf(SummaryTime(8, 30), SummaryTime(13, 0), SummaryTime(19, 0)),
            schedule.withTimeReplaced(SummaryTime(8, 0), SummaryTime(8, 30)).times,
        )
        assertEquals(schedule.times, schedule.withTimeReplaced(SummaryTime(12, 0), SummaryTime(12, 0)).times)
    }

    @Test
    fun `normalized canonicalises any list it was built with`() {
        val messy = SummarySchedule(
            enabled = true,
            times = listOf(
                SummaryTime(19, 0),
                SummaryTime(8, 0),
                SummaryTime(19, 0),
                SummaryTime(13, 0),
                SummaryTime(21, 0),
                SummaryTime(6, 0),
            ),
        )

        // Sorted, distinct, capped at four: the latest time is the one dropped.
        assertEquals(
            listOf(SummaryTime(6, 0), SummaryTime(8, 0), SummaryTime(13, 0), SummaryTime(19, 0)),
            messy.normalized().times,
        )
        assertEquals(SummarySchedule.DEFAULT_TIMES, SummarySchedule(times = emptyList()).normalized().times)
    }

    @Test
    fun `fromStored drops unreadable times and falls back to defaults`() {
        assertEquals(
            SummarySchedule(enabled = true, times = listOf(SummaryTime(7, 15), SummaryTime(20, 0))),
            SummarySchedule.fromStored(enabled = true, times = listOf("20:00", "junk", "7:15", "25:00")),
        )
        assertEquals(SummarySchedule(), SummarySchedule.fromStored(enabled = null, times = null))
        assertEquals(
            SummarySchedule(enabled = true),
            SummarySchedule.fromStored(enabled = true, times = listOf("junk")),
        )
        assertEquals(
            listOf(SummaryTime(8, 0)),
            SummarySchedule.fromStored(enabled = false, times = listOf("8:00", "08:00")).times,
        )
    }
}
