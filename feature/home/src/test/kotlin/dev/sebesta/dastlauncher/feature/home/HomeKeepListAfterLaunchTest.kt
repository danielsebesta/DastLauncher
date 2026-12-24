package dev.sebesta.dastlauncher.feature.home

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.usage.ResumedApps
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.returning.LaunchReturnPolicy
import dev.sebesta.dastlauncher.feature.home.returning.RETURN_WINDOW_MILLIS
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeKeepListAfterLaunchTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val maps = PreviewData.apps.first { it.label == "Maps" }
    private var elapsed = 0L
    private var resumed: List<String>? = null

    private fun viewModel() = testHomeViewModel(
        FakeSettingsRepository(),
        returnPolicy = LaunchReturnPolicy(
            resumedApps = ResumedApps { _, _ -> resumed },
            elapsedClock = { elapsed },
            wallClock = { elapsed },
        ),
    )

    private suspend fun ReceiveTurbine<HomeUiState>.awaitReady(): HomeUiState.Ready =
        awaitItem() as HomeUiState.Ready

    private fun HomeViewModel.ready(): HomeUiState.Ready = uiState.value as HomeUiState.Ready

    private fun HomeViewModel.openTheListAndLaunch() {
        onEvent(HomeEvent.Started)
        onEvent(HomeEvent.Resumed)
        onEvent(HomeEvent.AppListOpenChanged(open = true))
        onEvent(HomeEvent.AppLaunchRequested(maps, bounds = null))
    }

    private fun HomeViewModel.launchFromTheOpenList() {
        openTheListAndLaunch()
        onEvent(HomeEvent.Stopped)
    }

    private fun HomeViewModel.returnWithTheHomeGesture() {
        onEvent(HomeEvent.Started)
        onEvent(HomeEvent.HomePressed)
        onEvent(HomeEvent.Resumed)
    }

    @Test
    fun backWithinTheWindowKeepsTheListWhereItWas() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            viewModel.launchFromTheOpenList()
            elapsed += RETURN_WINDOW_MILLIS - 1

            viewModel.onEvent(HomeEvent.Started)

            assertEquals(0, viewModel.ready().restRequests)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun backAfterTheWindowReturnsHomeToRest() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            viewModel.launchFromTheOpenList()
            elapsed += RETURN_WINDOW_MILLIS + 1

            viewModel.onEvent(HomeEvent.Started)

            while (awaitReady().restRequests < 1) Unit
            assertEquals(1, viewModel.ready().restRequests)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun backAfterAnotherAppCameUpReturnsHomeToRest() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            viewModel.launchFromTheOpenList()
            elapsed += 2_000
            resumed = listOf(maps.id.packageName, "com.example.chat")

            viewModel.onEvent(HomeEvent.Started)

            while (awaitReady().restRequests < 1) Unit
            assertEquals(1, viewModel.ready().restRequests)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun theHomeGestureWithinTheWindowKeepsTheListToo() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            viewModel.launchFromTheOpenList()
            elapsed += RETURN_WINDOW_MILLIS - 1

            viewModel.returnWithTheHomeGesture()

            assertEquals(0, viewModel.ready().restRequests)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun theHomeGestureKeepsTheListEvenBeforeTheAppCoversHome() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            viewModel.openTheListAndLaunch()
            elapsed += 300

            assertTrue(viewModel.keepsPlaceOnArrival())
            viewModel.onEvent(HomeEvent.HomePressed)
            viewModel.onEvent(HomeEvent.Resumed)

            assertEquals(0, viewModel.ready().restRequests)
            assertFalse(viewModel.keepsPlaceOnArrival())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun pressingHomeOnceMoreOnTheKeptListReturnsHomeToRest() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            viewModel.launchFromTheOpenList()
            elapsed += 500
            viewModel.returnWithTheHomeGesture()

            viewModel.onEvent(HomeEvent.HomePressed)

            while (awaitReady().restRequests < 1) Unit
            assertEquals(1, viewModel.ready().restRequests)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun theHomeGestureAfterTheWindowReturnsHomeToRest() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            viewModel.launchFromTheOpenList()
            elapsed += RETURN_WINDOW_MILLIS + 1

            viewModel.onEvent(HomeEvent.Started)
            assertFalse(viewModel.keepsPlaceOnArrival())
            viewModel.onEvent(HomeEvent.HomePressed)

            while (awaitReady().restRequests < 1) Unit
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun turningTheScreenOffWhileAwayReturnsHomeToRest() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            viewModel.launchFromTheOpenList()

            viewModel.onEvent(HomeEvent.ScreenTurnedOff)
            elapsed += 500
            viewModel.onEvent(HomeEvent.Started)

            while (awaitReady().restRequests < 1) Unit
            assertEquals(1, viewModel.ready().restRequests)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun aLaterStopAfterTheWayBackReturnsTheColumnToRest() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            viewModel.launchFromTheOpenList()
            viewModel.onEvent(HomeEvent.Started)

            viewModel.onEvent(HomeEvent.Stopped)

            while (awaitReady().restRequests < 1) Unit
            assertEquals(1, viewModel.ready().restRequests)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun anAppOpenedWhileSearchCoversHomeNeverKeepsTheList() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            viewModel.onEvent(HomeEvent.Started)
            viewModel.onEvent(HomeEvent.AppListOpenChanged(open = true))
            viewModel.onEvent(HomeEvent.SearchCoveredChanged(covered = true))

            viewModel.onEvent(HomeEvent.Stopped)

            while (awaitReady().restRequests < 1) Unit
            assertEquals(1, viewModel.ready().restRequests)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
