package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.feature.home.data.FakeAppIndexRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Audit M9: home's content is derived on the injected dispatcher, never inline on the main thread. */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeDerivationDispatcherTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val derivation = StandardTestDispatcher(mainDispatcherRule.testDispatcher.scheduler)
    private val appIndex = FakeAppIndexRepository()

    private fun viewModel() = testHomeViewModel(
        settings = FakeSettingsRepository(),
        appIndex = appIndex,
        derivationDispatcher = derivation,
    )

    @Test
    fun theReadyStateWaitsForTheDerivationDispatcher() = runTest {
        val viewModel = viewModel()
        backgroundScope.launch { viewModel.uiState.collect {} }

        assertEquals(HomeUiState.Loading, viewModel.uiState.value)

        derivation.scheduler.runCurrent()

        assertTrue(viewModel.uiState.value is HomeUiState.Ready)
    }

    @Test
    fun anIndexChangeReachesTheScreenOnlyThroughTheDerivationDispatcher() = runTest {
        val viewModel = viewModel()
        backgroundScope.launch { viewModel.uiState.collect {} }
        derivation.scheduler.runCurrent()
        val before = viewModel.uiState.value as HomeUiState.Ready
        val dropped = appIndex.current.value.sections.first().entries.first()

        appIndex.current.value = appIndex.current.value.copy(sections = appIndex.current.value.sections.drop(1))

        assertEquals(before, viewModel.uiState.value)

        derivation.scheduler.runCurrent()

        val after = viewModel.uiState.value as HomeUiState.Ready
        assertTrue(before.sections.flatMap { it.entries }.any { it.id == dropped.id })
        assertTrue(after.sections.flatMap { it.entries }.none { it.id == dropped.id })
    }
}
