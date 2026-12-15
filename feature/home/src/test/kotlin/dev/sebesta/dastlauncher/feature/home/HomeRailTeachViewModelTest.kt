package dev.sebesta.dastlauncher.feature.home

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.feature.home.data.FakeRailTeachStore
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.RAIL_TEACH_MAX_SHOWINGS
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** The rail teach hint's showing budget and its per-start latch (parity O4). */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeRailTeachViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun viewModel(
        store: FakeRailTeachStore,
        preferences: HomePreferences = HomePreferences(),
    ) = testHomeViewModel(
        settings = FakeSettingsRepository(),
        homePreferences = preferences,
        railTeachStore = store,
    )

    private suspend fun ReceiveTurbine<HomeUiState>.awaitReady(): HomeUiState.Ready {
        while (true) {
            val item = awaitItem()
            if (item is HomeUiState.Ready) return item
        }
    }

    private suspend fun ReceiveTurbine<HomeUiState>.awaitReadyWhere(
        predicate: (HomeUiState.Ready) -> Boolean,
    ): HomeUiState.Ready {
        while (true) {
            val ready = awaitReady()
            if (predicate(ready)) return ready
        }
    }

    @Test
    fun theHintIsOfferedWhileShowingsRemain() = runTest {
        viewModel(FakeRailTeachStore()).uiState.test {
            assertTrue(awaitReadyWhere { it.railTeach }.railTeach)
        }
    }

    @Test
    fun aSpentBudgetNeverOffersTheHint() = runTest {
        val viewModel = viewModel(FakeRailTeachStore(RAIL_TEACH_MAX_SHOWINGS))

        viewModel.uiState.test {
            assertFalse(awaitReady().railTeach)

            viewModel.onEvent(HomeEvent.Stopped)
            viewModel.onEvent(HomeEvent.Started)
            assertFalse(awaitReady().railTeach)
        }
    }

    @Test
    fun theHintStaysAwayWhileTheRailIsHidden() = runTest {
        val viewModel = viewModel(FakeRailTeachStore(), HomePreferences(showRail = false))

        viewModel.uiState.test {
            assertFalse(awaitReady().railTeach)

            viewModel.onEvent(HomeEvent.Stopped)
            viewModel.onEvent(HomeEvent.Started)
            assertFalse(awaitReady().railTeach)
        }
    }

    @Test
    fun aDismissalHidesTheHintForThisStartAndCountsOnce() = runTest {
        val store = FakeRailTeachStore()
        val viewModel = viewModel(store)

        viewModel.uiState.test {
            awaitReadyWhere { it.railTeach }

            viewModel.onEvent(HomeEvent.RailTeachDismissed)
            assertFalse(awaitReadyWhere { !it.railTeach }.railTeach)
            assertEquals(1, store.timesShown.value)

            // A second report in the same start — a rail touch after the loops finished — counts nothing.
            viewModel.onEvent(HomeEvent.RailTeachDismissed)
            assertEquals(1, store.timesShown.value)
        }
    }

    @Test
    fun theHintReturnsOnEachStartUntilItsShowingsRunOut() = runTest {
        val store = FakeRailTeachStore()
        val viewModel = viewModel(store)

        viewModel.uiState.test {
            awaitReadyWhere { it.railTeach }

            repeat(RAIL_TEACH_MAX_SHOWINGS) { showing ->
                viewModel.onEvent(HomeEvent.RailTeachDismissed)
                awaitReadyWhere { !it.railTeach }
                assertEquals(showing + 1, store.timesShown.value)

                viewModel.onEvent(HomeEvent.Stopped)
                viewModel.onEvent(HomeEvent.Started)
                val eligible = showing + 1 < RAIL_TEACH_MAX_SHOWINGS
                awaitReadyWhere { it.railTeach == eligible }
            }

            // The budget is spent: further stops and starts never offer it again.
            viewModel.onEvent(HomeEvent.Stopped)
            viewModel.onEvent(HomeEvent.Started)
            assertFalse(awaitReadyWhere { !it.railTeach }.railTeach)
        }
    }
}
