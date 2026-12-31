package dev.sebesta.dastlauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ModeScheduleEndTest {
    @Test
    fun `a day schedule ends the same day`() {
        assertEquals(90, ModeSchedule(setOf(1), at(9), at(17)).minutesUntilEnd(day = 1, minute = at(15, 30)))
    }

    @Test
    fun `a night schedule ends the next morning, also from Sunday to Monday`() {
        val night = ModeSchedule(setOf(7), at(22), at(6))

        assertEquals(7 * 60, night.minutesUntilEnd(day = 7, minute = at(23)))
        assertEquals(60, night.minutesUntilEnd(day = 1, minute = at(5)))
    }

    @Test
    fun `a schedule that is not running has no end`() {
        assertNull(ModeSchedule(setOf(1), at(9), at(17)).minutesUntilEnd(day = 2, minute = at(10)))
    }

    @Test
    fun `a schedule that covers every hour of the week never ends`() {
        assertNull(ModeSchedule((1..7).toSet(), at(9), at(9)).minutesUntilEnd(day = 3, minute = at(12)))
    }

    @Test
    fun `a whole-day schedule ends when the next day is free`() {
        assertEquals(21 * 60, ModeSchedule(setOf(3), at(9), at(9)).minutesUntilEnd(day = 3, minute = at(12)))
    }

    private fun at(hour: Int, minute: Int = 0): Int = hour * 60 + minute
}
