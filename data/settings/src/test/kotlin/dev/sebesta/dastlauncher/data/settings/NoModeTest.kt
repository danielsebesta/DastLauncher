package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.LauncherModes
import dev.sebesta.dastlauncher.core.model.ModeSchedule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime

class NoModeTest {
    private val store = RecordingStore()
    private val friday = ZonedDateTime.of(2027, 1, 1, 15, 25, 30, 0, ZoneId.of("Europe/Prague"))
    private val work = LauncherMode("work", "Work", schedule = ModeSchedule(setOf(1, 2, 3, 4, 5), 9 * 60, 17 * 60))

    @Test
    fun `a running schedule stays away until the next one starts`() = runTest {
        store.chooseNoMode(listOf(work), friday)

        assertEquals(LauncherModes.NO_MODE, store.manualModeId.value)
        assertEquals(friday.plusDays(3).withHour(9).withMinute(0).withSecond(0), friday.plus(store.length))
    }

    @Test
    fun `another mode that starts sooner ends it`() = runTest {
        val evening = LauncherMode("evening", "Evening", schedule = ModeSchedule((1..7).toSet(), 20 * 60, 23 * 60))

        store.chooseNoMode(listOf(work, evening), friday)

        assertEquals(friday.withHour(20).withMinute(0).withSecond(0), friday.plus(store.length))
    }

    @Test
    fun `a mode tied to do not disturb stays away with no set end`() = runTest {
        store.chooseNoMode(listOf(LauncherMode("quiet", "Quiet", followsDoNotDisturb = true)), friday)

        assertEquals(LauncherModes.NO_MODE, store.manualModeId.value)
        assertNull(store.length)
    }

    @Test
    fun `without automatic modes it only removes the pin`() = runTest {
        store.manualModeId.value = "detox"

        store.chooseNoMode(listOf(LauncherMode("detox", "Detox")), friday)

        assertNull(store.manualModeId.value)
    }

    private class RecordingStore : ModesOverrideStore {
        override val manualModeId = MutableStateFlow<String?>(null)
        override val timerEndsAt = MutableStateFlow<Long?>(null)
        var length: Duration? = null

        override suspend fun setManualModeId(modeId: String?) {
            manualModeId.value = modeId
        }

        override suspend fun startTimer(modeId: String, duration: Duration) {
            length = duration
            manualModeId.value = modeId
        }
    }
}
