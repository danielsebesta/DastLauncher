package dev.sebesta.dastlauncher.feature.home

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeCornerActionsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun viewModel(enabled: Boolean) = testHomeViewModel(
        settings = FakeSettingsRepository(),
        homePreferences = HomePreferences(cornerActionEnabled = enabled),
    )

    private suspend fun ReceiveTurbine<HomeUiState>.awaitReady(): HomeUiState.Ready =
        awaitItem() as HomeUiState.Ready

    @Test
    fun theCornerActionsSheetOpensAndCloses() = runTest {
        val viewModel = viewModel(enabled = true)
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

    @Test
    fun theSettingOffKeepsTheSheetClosed() = runTest {
        val viewModel = viewModel(enabled = false)
        viewModel.uiState.test {
            awaitReady()

            viewModel.onEvent(HomeEvent.CornerActionsRequested)
            advanceUntilIdle()

            val state = viewModel.uiState.value as HomeUiState.Ready
            assertFalse(state.cornerActionsOpen)
            assertFalse(state.sheetOpen)
        }
    }
}
