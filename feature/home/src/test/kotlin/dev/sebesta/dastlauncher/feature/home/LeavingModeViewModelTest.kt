package dev.sebesta.dastlauncher.feature.home

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.LauncherModes
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ModeSchedule
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.library.InMemoryModesStore
import dev.sebesta.dastlauncher.feature.usagebreaker.PauseReason
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LeavingModeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val hidden = listOf(ModeEntry("com.example.video", "Main", ProfileKind.Personal))
    private val detox = LauncherMode("detox", "Detox", hidden = hidden)
    private val work = LauncherMode("work", "Work", hidden = hidden)
    private val override = FakeModesOverrideStore("detox", System.currentTimeMillis() + HOUR_MS)
    private val allDay = ModeSchedule((1..7).toSet(), startMinute = 0, endMinute = 0)
    private var everyDay = false
    private val viewModel by lazy {
        testHomeViewModel(
            settings = FakeSettingsRepository(),
            derivationDispatcher = mainDispatcherRule.testDispatcher,
            modesStore = InMemoryModesStore(listOf(detox.copy(schedule = allDay.takeIf { everyDay }), work)),
            modesOverride = override,
        )
    }

    @Test
    fun `leaving waits for the pause and then ends the mode`() = whilePaused {
        assertEquals("detox", override.manualModeId.value)

        viewModel.onEvent(HomeEvent.UsageBreakerOpenAnyway)

        awaitNoPause()
        assertNull(override.manualModeId.value)
    }

    @Test
    fun `not now keeps the mode`() = whilePaused {
        viewModel.onEvent(HomeEvent.UsageBreakerNotNow)

        awaitNoPause()
        assertEquals("detox", override.manualModeId.value)
    }

    @Test
    fun `the home button closes the pause and keeps the mode`() = whilePaused {
        viewModel.onHomePressed()

        awaitNoPause()
        assertTrue(viewModel.isAtRest)
        assertEquals("detox", override.manualModeId.value)
    }

    @Test
    fun `home is free again when the mode ends during the pause`() = whilePaused {
        override.setManualModeId(null)

        awaitNoPause()
        assertTrue(viewModel.isAtRest)
    }

    @Test
    fun `a choice made for one mode does not end the next one`() = whilePaused {
        override.setManualModeId("work")
        awaitNoPause()

        viewModel.onEvent(HomeEvent.UsageBreakerOpenAnyway)

        assertEquals("work", override.manualModeId.value)
    }

    @Test
    fun `a mode pinned without a timer pauses too`() {
        override.timerEndsAt.value = null
        whilePaused {
            viewModel.onEvent(HomeEvent.UsageBreakerNotNow)

            awaitNoPause()
            assertEquals("detox", override.manualModeId.value)
        }
    }

    @Test
    fun `no mode pauses and then keeps a running schedule away`() {
        everyDay = true
        whilePaused(choice = LauncherModes.NO_MODE) {
            viewModel.onEvent(HomeEvent.UsageBreakerOpenAnyway)

            awaitReadyState { it.breakerPause == null && it.modeSwitcher.activeModeId == null }
            assertEquals(LauncherModes.NO_MODE, override.manualModeId.value)
        }
    }

    private fun whilePaused(choice: String? = null, check: suspend ReceiveTurbine<HomeUiState>.() -> Unit) = runTest {
        viewModel.uiState.test {
            awaitReadyState { it.modeSwitcher.activeModeId == "detox" }
            viewModel.onEvent(HomeEvent.Started)
            viewModel.onEvent(HomeEvent.ModeChosen(choice))
            val pause = awaitReadyState { it.breakerPause != null }.breakerPause
            assertEquals(BreakerPause("Detox", PauseReason.LeaveMode), pause)
            assertFalse(viewModel.isAtRest)
            check()
            cancelAndIgnoreRemainingEvents()
        }
    }

    private suspend fun ReceiveTurbine<HomeUiState>.awaitNoPause() {
        awaitReadyState { it.breakerPause == null }
    }

    private suspend fun ReceiveTurbine<HomeUiState>.awaitReadyState(
        matches: (HomeUiState.Ready) -> Boolean,
    ): HomeUiState.Ready {
        while (true) {
            val state = awaitItem()
            if (state is HomeUiState.Ready && matches(state)) return state
        }
    }

    private companion object {
        const val HOUR_MS = 3_600_000L
    }
}
