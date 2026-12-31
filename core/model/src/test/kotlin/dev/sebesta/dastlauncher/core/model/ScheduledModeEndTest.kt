package dev.sebesta.dastlauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScheduledModeEndTest {
    @Test
    fun `a day schedule ends the same day`() {
        assertEquals(90, listOf(mode("work", setOf(1), 9, 17)).minutesUntilScheduleLeaves("work", 1, at(15, 30)))
    }

    @Test
    fun `a night schedule ends the next morning, also from Sunday to Monday`() {
        val night = listOf(mode("night", setOf(7), 22, 6))

        assertEquals(7 * 60, night.minutesUntilScheduleLeaves("night", day = 7, minute = at(23)))
        assertEquals(60, night.minutesUntilScheduleLeaves("night", day = 1, minute = at(5)))
    }

    @Test
    fun `a mode that comes first in the list ends the one below it`() {
        val modes = listOf(mode("meeting", setOf(1), 15, 16), mode("work", setOf(1), 9, 17))

        assertEquals(3 * 60, modes.minutesUntilScheduleLeaves("work", day = 1, minute = at(12)))
    }

    @Test
    fun `a mode further down the list changes nothing`() {
        val modes = listOf(mode("work", setOf(1), 9, 17), mode("lunch", setOf(1), 12, 13))

        assertEquals(6 * 60, modes.minutesUntilScheduleLeaves("work", day = 1, minute = at(11)))
    }

    @Test
    fun `a schedule that goes on for more than a day has an end only on its last day`() {
        val modes = listOf(mode("trip", setOf(1, 2), 9, 9))

        assertNull(modes.minutesUntilScheduleLeaves("trip", day = 1, minute = at(8, 59) + 1))
        assertEquals(21 * 60, modes.minutesUntilScheduleLeaves("trip", day = 2, minute = at(12)))
    }

    @Test
    fun `a schedule that covers the whole week never ends`() {
        assertNull(listOf(mode("always", (1..7).toSet(), 9, 9)).minutesUntilScheduleLeaves("always", 3, at(12)))
    }

    private fun mode(id: String, days: Set<Int>, from: Int, to: Int) =
        LauncherMode(id, id, schedule = ModeSchedule(days, at(from), at(to)))

    private fun at(hour: Int, minute: Int = 0): Int = hour * 60 + minute
}
