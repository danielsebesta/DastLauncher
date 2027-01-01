package dev.sebesta.dastlauncher.feature.settings.modes

import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.LauncherModes
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ModeSchedule
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.library.ModesStore
import dev.sebesta.dastlauncher.feature.settings.fakes.DoNotDisturbOff
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeActiveFocusMode
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeModesOverrideStore
import dev.sebesta.dastlauncher.feature.settings.fakes.FixedPauseSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LeavingModeInSettingsTest {
    private val dispatcher = StandardTestDispatcher()
    private val allDay = ModeSchedule((1..7).toSet(), startMinute = 0, endMinute = 0)
    private val detox = LauncherMode(
        id = "detox",
        name = "Detox",
        hidden = listOf(ModeEntry("com.example.video", "Main", ProfileKind.Personal)),
        schedule = allDay,
    )
    private val store = object : ModesStore {
        override val modes = MutableStateFlow(listOf(detox))

        override suspend fun replaceAll(next: List<LauncherMode>): List<LauncherMode> = next.also { modes.value = it }
    }
    private val override = FakeModesOverrideStore()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun noModeWaitsForThePause() = whilePaused { viewModel ->
        assertNull(override.manualModeId.value)

        viewModel.leaveMode()
        runCurrent()

        assertEquals(LauncherModes.NO_MODE, override.manualModeId.value)
    }

    @Test
    fun stayingKeepsTheMode() = whilePaused { viewModel ->
        viewModel.stayInMode()
        runCurrent()

        assertNull(override.manualModeId.value)
    }

    private fun whilePaused(
        check: suspend TestScope.(ModesViewModel) -> Unit,
    ) = runTest(dispatcher) {
        val viewModel = ModesViewModel(store, override, FakeActiveFocusMode(), DoNotDisturbOff, FixedPauseSettings)
        viewModel.leavingMode.test {
            assertNull(awaitItem())
            viewModel.chooseMode(LauncherModes.NO_MODE)
            assertEquals("Detox", awaitItem()?.name)
            check(viewModel)
            assertNull(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
