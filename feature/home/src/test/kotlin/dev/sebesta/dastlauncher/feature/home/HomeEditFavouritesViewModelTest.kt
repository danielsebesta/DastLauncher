package dev.sebesta.dastlauncher.feature.home

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.ProfileKind
import dev.sebesta.dastlauncher.feature.home.data.FakeHomeLibrarySource
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.ui.rowId
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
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
    fun aReorderMovesTheNamedRowsEvenWithAnUnshownRowBetween() = runTest {
        val gone = FavouriteItem.App(AppKey("preview.gone", "Main", ProfileKind.Personal))
        val maps = PreviewData.apps.first { it.label == "Maps" }
        val phone = PreviewData.favourites.first()
        val library = FakeHomeLibrarySource()
        library.addFavourite(maps)
        library.addFavourite(phone)
        val (first, second) = library.rows.value
        library.rows.value = listOf(first, gone, second)
        val viewModel = testHomeViewModel(FakeSettingsRepository(), library = library)

        viewModel.uiState.test {
            assertEquals(listOf(maps, phone), awaitReady().favourites)

            viewModel.onEvent(HomeEvent.Reorder(rowId(phone.id), rowId(maps.id)))

            assertEquals(listOf(phone, maps), awaitReady().favourites)
            assertEquals(listOf(second, first, gone), library.rows.value)
        }
    }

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
