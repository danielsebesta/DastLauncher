package dev.sebesta.dastlauncher.feature.home.modes

import dev.sebesta.dastlauncher.core.model.ActiveMode
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeActivation
import dev.sebesta.dastlauncher.core.model.ModeSchedule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

class ModeEndingTest {
    private val mode = LauncherMode("detox", "Detox", schedule = ModeSchedule(setOf(4), 9 * 60, 17 * 60))
    private val thursday = LocalDateTime.of(2026, 12, 31, 15, 20, 45)

    @Test
    fun `a timer ends when it was set to`() {
        assertEquals(
            TIMER,
            ActiveMode(mode, ModeActivation.Manual).endsAt(listOf(mode), thursday, TIMER, ZoneOffset.UTC),
        )
    }

    @Test
    fun `a pinned mode without a timer has no end`() {
        assertNull(ActiveMode(mode, ModeActivation.Manual).endsAt(listOf(mode), thursday, null, ZoneOffset.UTC))
    }

    @Test
    fun `a scheduled mode ends on the full minute of its schedule`() {
        val end = LocalDateTime.of(2026, 12, 31, 17, 0).toInstant(ZoneOffset.UTC).toEpochMilli()

        assertEquals(
            end,
            ActiveMode(mode, ModeActivation.Schedule).endsAt(listOf(mode), thursday, TIMER, ZoneOffset.UTC),
        )
    }

    @Test
    fun `nobody knows when a tag or Do Not Disturb ends`() {
        listOf(ModeActivation.Nfc, ModeActivation.DoNotDisturb).forEach { activation ->
            assertNull(ActiveMode(mode, activation).endsAt(listOf(mode), thursday, TIMER, ZoneOffset.UTC))
        }
    }

    @Test
    fun `an end inside the hour that summer time skips is the moment of the change`() {
        val newYork = ZoneId.of("America/New_York")
        val night = LauncherMode("night", "Night", schedule = ModeSchedule(setOf(7), 60, 150))
        val sunday = LocalDateTime.of(2026, 3, 8, 1, 30)
        val threeInTheMorning = LocalDateTime.of(2026, 3, 8, 3, 0).atZone(newYork).toInstant().toEpochMilli()

        val end = ActiveMode(night, ModeActivation.Schedule).endsAt(listOf(night), sunday, null, newYork)

        assertEquals(threeInTheMorning, end)
    }

    private companion object {
        const val TIMER = 1_798_740_000_000L
    }
}
