package dev.sebesta.dastlauncher.data.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/** The scheduled summary's value types: the times it can hold and how a stored or backed-up value reads. */
class SummaryScheduleTest {
    @Test
    fun aTimeReadsOnlyInItsFormattedShape() {
        assertEquals(SummaryTime(8, 5), SummaryTime.parse("08:05"))
        assertEquals(SummaryTime(8, 5), SummaryTime.parse(" 8:05 "))
        assertEquals("08:05", SummaryTime(8, 5).format())
        listOf("", "24:00", "12:60", "12:5", "-1:00", "12", "12:00:00", "ab:cd").forEach { text ->
            assertNull(text, SummaryTime.parse(text))
        }
    }

    @Test
    fun aScheduleKeepsItsTimesSortedWithoutDuplicates() {
        val schedule = SummarySchedule(true, listOf(SummaryTime(19, 0), SummaryTime(8, 0), SummaryTime(8, 0)))

        assertEquals(listOf(SummaryTime(8, 0), SummaryTime(19, 0)), schedule.normalized().times)
    }

    @Test
    fun aScheduleHoldsAtMostFourTimes() {
        var schedule = SummarySchedule(true, listOf(SummaryTime(6, 0)))
        listOf(9, 12, 15, 18).forEach { hour -> schedule = schedule.withTime(SummaryTime(hour, 0)) }

        assertEquals(4, schedule.times.size)
        assertEquals(false, schedule.canAddTime)
        assertEquals(listOf(6, 9, 12, 15), schedule.times.map { it.hour })
    }

    @Test
    fun theLastTimeCannotBeRemoved() {
        val single = SummarySchedule(true, listOf(SummaryTime(8, 0)))

        assertSame(single, single.withoutTime(SummaryTime(8, 0)))
        assertEquals(
            listOf(SummaryTime(13, 0)),
            SummarySchedule(true, listOf(SummaryTime(8, 0), SummaryTime(13, 0))).withoutTime(SummaryTime(8, 0)).times,
        )
    }

    @Test
    fun movingATimeOntoAnotherMergesThem() {
        val schedule = SummarySchedule(true, listOf(SummaryTime(8, 0), SummaryTime(13, 0)))

        assertEquals(listOf(SummaryTime(13, 0)), schedule.withTimeReplaced(SummaryTime(8, 0), SummaryTime(13, 0)).times)
    }

    @Test
    fun storedTextThatDoesNotReadFallsBackToDefaults() {
        assertEquals(SummarySchedule(), SummarySchedule.fromStored(null, null))
        assertEquals(SummarySchedule(enabled = true), SummarySchedule.fromStored(true, listOf("x", "99:99")))
        assertEquals(
            SummarySchedule(true, listOf(SummaryTime(7, 30), SummaryTime(21, 0))),
            SummarySchedule.fromStored(true, listOf("21:00", "bad", "07:30", "7:30")),
        )
    }

    @Test
    fun theDefaultsAreThreeDailyTimes() {
        assertTrue(SummarySchedule.DEFAULT_TIMES.size <= SummarySchedule.MAX_TIMES)
        assertEquals(listOf(480, 780, 1_140), SummarySchedule.DEFAULT_TIMES.map { it.minutesOfDay })
    }
}
