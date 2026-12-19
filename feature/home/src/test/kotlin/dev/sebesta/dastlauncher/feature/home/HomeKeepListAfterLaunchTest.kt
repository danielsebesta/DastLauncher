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
            viewModel.onEvent(HomeEvent.HomePressed)
            viewModel.onEvent(HomeEvent.Started)

            assertEquals(0, (viewModel.uiState.value as HomeUiState.Ready).restRequests)

            viewModel.onEvent(HomeEvent.TouchEnded)
            viewModel.onEvent(HomeEvent.HomePressed)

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

            viewModel.onEvent(HomeEvent.Stopped)

            while (awaitReady().restRequests < 1) Unit
            Thread.sleep(SETTLE_CHECK_MS)
            assertEquals(1, (viewModel.uiState.value as HomeUiState.Ready).restRequests)
            cancelAndIgnoreRemainingEvents()
        }
    }
}

private const val SETTLE_CHECK_MS = 300L
