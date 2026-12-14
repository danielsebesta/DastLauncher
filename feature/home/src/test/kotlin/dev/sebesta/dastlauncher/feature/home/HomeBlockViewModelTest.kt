package dev.sebesta.dastlauncher.feature.home

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** "Move clock & favourites": the edit mode, and what is stored when the block is moved or reset. */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeBlockViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val settings = FakeSettingsRepository()

    private fun viewModel() = testHomeViewModel(settings)

    private suspend fun ReceiveTurbine<HomeUiState>.awaitReady(): HomeUiState.Ready =
        awaitItem() as HomeUiState.Ready

    @Test
    fun theMoveModeOpensAndClosesAndAHomePressClosesItToo() = runTest {
        val viewModel = viewModel()

        viewModel.uiState.test {
            assertFalse(awaitReady().movingBlock)
            viewModel.onEvent(HomeBlockEvent.MoveRequested)
            assertTrue(awaitReady().movingBlock)
            viewModel.onEvent(HomeBlockEvent.Done)
            assertFalse(awaitReady().movingBlock)
            viewModel.onEvent(HomeBlockEvent.MoveRequested)
            assertTrue(awaitReady().movingBlock)
            viewModel.onEvent(HomeEvent.HomePressed)
            assertFalse(awaitReady().movingBlock)
        }
    }

    @Test
    fun aMovedBlockIsStoredAndResetStoresTheDefault() = runTest {
        val viewModel = viewModel()

        viewModel.onEvent(HomeBlockEvent.Moved(96))
        advanceUntilIdle()
        assertEquals(96, settings.homeState.value.blockOffsetDp)

        viewModel.onEvent(HomeBlockEvent.Reset)
        advanceUntilIdle()
        assertEquals(0, settings.homeState.value.blockOffsetDp)
    }
}
