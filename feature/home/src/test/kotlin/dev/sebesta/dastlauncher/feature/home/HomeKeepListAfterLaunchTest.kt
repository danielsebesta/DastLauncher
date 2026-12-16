package dev.sebesta.dastlauncher.feature.home

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Coming back from an app opened in the list lands where the list was left (home-and-rail spec, rules 10 and 11). */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeKeepListAfterLaunchTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val maps = PreviewData.apps.first { it.label == "Maps" }

    private fun viewModel() = testHomeViewModel(FakeSettingsRepository())

    private suspend fun ReceiveTurbine<HomeUiState>.awaitReady(): HomeUiState.Ready =
        awaitItem() as HomeUiState.Ready

    @Test
    fun anAppOpenedFromARowKeepsTheColumnWhereItWasForTheWayBack() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            viewModel.onEvent(HomeEvent.Started)
            viewModel.onEvent(HomeEvent.AppListOpenChanged(open = true))

            viewModel.onEvent(HomeEvent.AppLaunchRequested(maps, bounds = null))
            viewModel.onEvent(HomeEvent.Stopped)
            // Home brings the launcher back: the press arrives before the start, and the list stays where it was.
            viewModel.onEvent(HomeEvent.HomePressed)
            viewModel.onEvent(HomeEvent.Started)

            assertEquals(0, (viewModel.uiState.value as HomeUiState.Ready).restRequests)

            // Once back, a Home press closes the list as always.
            viewModel.onEvent(HomeEvent.TouchEnded)
            viewModel.onEvent(HomeEvent.HomePressed)

            // Had the way back closed the list too, this would reach two.
            while (awaitReady().restRequests < 1) Unit
            Thread.sleep(SETTLE_CHECK_MS)
            assertEquals(1, (viewModel.uiState.value as HomeUiState.Ready).restRequests)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun aLaterStopAfterTheWayBackReturnsTheColumnToRest() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            viewModel.onEvent(HomeEvent.Started)
            viewModel.onEvent(HomeEvent.AppLaunchRequested(maps, bounds = null))
            viewModel.onEvent(HomeEvent.Stopped)
            viewModel.onEvent(HomeEvent.Started)

            // A second stop, say the screen turning off, is not the launch any more.
            viewModel.onEvent(HomeEvent.Stopped)

            while (awaitReady().restRequests < 1) Unit
            Thread.sleep(SETTLE_CHECK_MS)
            assertEquals(1, (viewModel.uiState.value as HomeUiState.Ready).restRequests)
            cancelAndIgnoreRemainingEvents()
        }
    }
}

/** Long enough for a stray later state to land before a test reads the current one. */
private const val SETTLE_CHECK_MS = 300L
