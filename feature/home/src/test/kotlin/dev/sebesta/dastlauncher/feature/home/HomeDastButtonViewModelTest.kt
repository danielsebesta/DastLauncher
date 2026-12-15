package dev.sebesta.dastlauncher.feature.home

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings
import dev.sebesta.dastlauncher.data.settings.DastButtonSlot
import dev.sebesta.dastlauncher.feature.home.dastbutton.FakeDastButtonDevice
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** The Dast Button in the view model (parity L7, X5): its state, the torch, the chooser and the X5 sheet. */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeDastButtonViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val settings = FakeSettingsRepository()
    private val device = FakeDastButtonDevice()

    private fun viewModel(button: DastButtonSettings = DastButtonSettings()) = testHomeViewModel(
        settings = settings,
        homePreferences = HomePreferences(dastButton = button),
        dastButtonDevice = device,
    )

    private suspend fun ReceiveTurbine<HomeUiState>.awaitReady(): HomeUiState.Ready =
        awaitItem() as HomeUiState.Ready

    private fun ready(viewModel: HomeViewModel) = viewModel.uiState.value as HomeUiState.Ready

    @Test
    fun theButtonTurnedOffIsNotInTheState() = runTest {
        val viewModel = viewModel(DastButtonSettings(enabled = false))
        viewModel.uiState.test {
            assertNull(awaitReady().dastButton)
        }
    }

    @Test
    fun theFlashlightTapSwitchesTheTorchAndTheIconFollows() = runTest {
        val viewModel = viewModel(DastButtonSettings(tap = DastButtonAction.Flashlight))
        viewModel.uiState.test {
            assertFalse(awaitReady().dastButton!!.torchOn)

            viewModel.onEvent(HomeEvent.FlashlightRequested)
            assertTrue(awaitReady().dastButton!!.torchOn)

            viewModel.onEvent(HomeEvent.FlashlightRequested)
            assertFalse(awaitReady().dastButton!!.torchOn)
        }
    }

    @Test
    fun aBusyTorchSaysWhy() = runTest {
        device.busy = true
        val viewModel = viewModel(DastButtonSettings(tap = DastButtonAction.Flashlight))
        viewModel.uiState.test {
            awaitReady()

            viewModel.onEvent(HomeEvent.FlashlightRequested)

            assertEquals(HomeMessage.FlashlightUnavailable, awaitReady().message)
        }
    }

    @Test
    fun aRefusedSystemAppSaysWhy() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()

            viewModel.onEvent(HomeEvent.SystemAppUnavailable)

            assertEquals(HomeMessage.SystemAppUnavailable, awaitReady().message)
        }
    }

    @Test
    fun theLockServiceTurnedOnWhileAwayShowsOnTheNextStart() = runTest {
        device.missing = setOf(DastButtonAction.LockScreen)
        val viewModel = viewModel(DastButtonSettings(tap = DastButtonAction.LockScreen))
        viewModel.uiState.test {
            assertEquals(DastButtonAction.Search, awaitReady().dastButton!!.tap)

            device.missing = emptySet()
            viewModel.onEvent(HomeEvent.Started)
            advanceUntilIdle()

            assertEquals(DastButtonAction.LockScreen, ready(viewModel).dastButton!!.tap)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun theChooserOpensCoversHomeAndWritesThePickToItsSlot() = runTest {
        settings.homeState.value = settings.homeState.value.copy(
            dastButton = DastButtonSettings(swipeUp = DastButtonAction.Calendar),
        )
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()

            viewModel.onEvent(HomeEvent.DastButtonChooserRequested)
            val open = awaitReady()
            assertTrue(open.dastChooserOpen)
            assertTrue(open.sheetOpen)

            viewModel.onEvent(HomeEvent.DastButtonPicked(DastButtonSlot.Tap, DastButtonAction.Alarms))
            advanceUntilIdle()

            assertFalse(ready(viewModel).dastChooserOpen)
            assertEquals(
                DastButtonSettings(tap = DastButtonAction.Alarms, swipeUp = DastButtonAction.Calendar),
                settings.homeState.value.dastButton,
            )
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun aSwipeUpPickWritesOnlyTheSwipeUpAndATapThatDoesNothingIsRefused() = runTest {
        settings.homeState.value = settings.homeState.value.copy(
            dastButton = DastButtonSettings(tap = DastButtonAction.Camera),
        )
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()

            viewModel.onEvent(HomeEvent.DastButtonPicked(DastButtonSlot.SwipeUp, DastButtonAction.Nothing))
            advanceUntilIdle()
            assertEquals(
                DastButtonSettings(tap = DastButtonAction.Camera, swipeUp = DastButtonAction.Nothing),
                settings.homeState.value.dastButton,
            )

            viewModel.onEvent(HomeEvent.DastButtonPicked(DastButtonSlot.Tap, DastButtonAction.Nothing))
            advanceUntilIdle()
            assertEquals(DastButtonAction.Camera, settings.homeState.value.dastButton.tap)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun theChooserClosesOnDismissAndOnStop() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()

            viewModel.onEvent(HomeEvent.DastButtonChooserRequested)
            assertTrue(awaitReady().dastChooserOpen)
            viewModel.onEvent(HomeEvent.DastButtonChooserDismissed)
            assertFalse(awaitReady().dastChooserOpen)

            viewModel.onEvent(HomeEvent.DastButtonChooserRequested)
            assertTrue(awaitReady().dastChooserOpen)
            viewModel.onEvent(HomeEvent.Stopped)
            assertFalse(awaitReady().dastChooserOpen)
        }
    }

    @Test
    fun theQuickActionsSheetOpensAndCloses() = runTest {
        val viewModel = viewModel(DastButtonSettings(tap = DastButtonAction.QuickActions))
        viewModel.uiState.test {
            awaitReady()

            viewModel.onEvent(HomeEvent.CornerActionsRequested)
            val open = awaitReady()
            assertTrue(open.cornerActionsOpen)
            assertTrue(open.sheetOpen)

            viewModel.onEvent(HomeEvent.Stopped)
            assertFalse(awaitReady().cornerActionsOpen)

            viewModel.onEvent(HomeEvent.CornerActionsRequested)
            assertTrue(awaitReady().cornerActionsOpen)

            viewModel.onEvent(HomeEvent.CornerActionsDismissed)
            val closed = awaitReady()
            assertFalse(closed.cornerActionsOpen)
            assertFalse(closed.sheetOpen)
        }
    }
}
