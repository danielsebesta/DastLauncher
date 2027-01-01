package dev.sebesta.dastlauncher.feature.home.modes

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.library.InMemoryModesStore
import dev.sebesta.dastlauncher.feature.home.DoNotDisturbOff
import dev.sebesta.dastlauncher.feature.home.FakeActiveFocusMode
import dev.sebesta.dastlauncher.feature.home.FakeModesOverrideStore
import dev.sebesta.dastlauncher.feature.home.FakeSettingsRepository
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.testHomeViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class AutomaticEndsTagModeTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val modes = InMemoryModesStore(
        listOf(LauncherMode("home", "Home", nfcTagId = "04a2"), LauncherMode("work", "Work")),
    )

    @Test
    fun `search and notifications stop following the tag mode`() = runTest(mainDispatcherRule.testDispatcher) {
        val controller = ModeLifecycleController(
            ApplicationProvider.getApplicationContext<Context>(),
            modes,
            FakeModesOverrideStore(),
            DoNotDisturbOff,
        )
        controller.onForegrounded()
        runCurrent()
        controller.onTagDiscovered("04a2")
        runCurrent()
        assertEquals("home", controller.mode.value?.id)

        controller.endTagMode()
        runCurrent()

        assertNull(controller.mode.value)
    }

    @Test
    fun `choosing automatic on home ends the tag mode everywhere`() = runTest(mainDispatcherRule.testDispatcher) {
        val focus = FakeActiveFocusMode()
        val viewModel = testHomeViewModel(
            settings = FakeSettingsRepository(),
            derivationDispatcher = mainDispatcherRule.testDispatcher,
            modesStore = modes,
            focusMode = focus,
        )
        runCurrent()
        viewModel.onEvent(HomeEvent.ModeNfcTagTapped("04a2"))
        runCurrent()

        viewModel.onEvent(HomeEvent.ModeChosen("work"))
        runCurrent()
        assertEquals(0, focus.endedTagModes)

        viewModel.onEvent(HomeEvent.ModeChosen(null))
        runCurrent()
        assertEquals(1, focus.endedTagModes)
    }
}
