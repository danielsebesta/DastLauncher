package dev.sebesta.dastlauncher.feature.home

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** The Edit favourites mode: the menu row opens it, Done closes it, and a Home press closes it too. */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeEditFavouritesViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private suspend fun ReceiveTurbine<HomeUiState>.awaitReady(): HomeUiState.Ready =
        awaitItem() as HomeUiState.Ready

    @Test
    fun theEditModeOpensFromTheMenuAndDoneClosesIt() = runTest {
        val viewModel = testHomeViewModel(FakeSettingsRepository())

        viewModel.uiState.test {
            assertFalse(awaitReady().editingFavourites)
            viewModel.onEvent(HomeEvent.EditFavouritesRequested)
            assertTrue(awaitReady().editingFavourites)
            viewModel.onEvent(HomeEvent.EditFavouritesDismissed)
            assertFalse(awaitReady().editingFavourites)
        }
    }

    @Test
    fun aHomePressClosesTheEditMode() = runTest {
        val viewModel = testHomeViewModel(FakeSettingsRepository())

        viewModel.uiState.test {
            awaitReady()
            viewModel.onEvent(HomeEvent.EditFavouritesRequested)
            assertTrue(awaitReady().editingFavourites)
            viewModel.onEvent(HomeEvent.HomePressed)
            assertFalse(awaitReady().editingFavourites)
        }
    }
}
