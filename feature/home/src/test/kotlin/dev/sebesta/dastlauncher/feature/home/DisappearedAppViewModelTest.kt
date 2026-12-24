package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.feature.home.data.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalCoroutinesApi::class)
class DisappearedAppViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val index = FakeAppIndexRepository()
    private val maps = PreviewData.apps.first { it.label == "Maps" }
    private val vault = PreviewData.entry("Vault", "V", ProfileKind.Private, PreviewData.PRIVATE_SERIAL)

    private fun TestScope.started() = testHomeViewModel(FakeSettingsRepository(), appIndex = index).also { viewModel ->
        backgroundScope.launch { viewModel.uiState.collect {} }
        runCurrent()
    }

    private fun HomeViewModel.ready() = uiState.value as HomeUiState.Ready

    @Test
    fun `an app that disappears under its sheet is named in a message`() = runTest {
        val viewModel = started()
        viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))
        runCurrent()
        assertNotNull(viewModel.ready().optionsFor)

        index.current.value = PreviewData.index.copy(
            sections = PreviewData.sections.map { section ->
                AppSection(section.label, section.entries.filter { it.id != maps.id })
            },
        )
        runCurrent()

        assertNull(viewModel.ready().optionsFor)
        assertEquals(HomeMessage.AppUnavailable("Maps"), viewModel.ready().message)
    }

    @Test
    fun `a locked private space closes the sheet without naming the app`() = runTest {
        val unlocked = PrivateSpace(
            serial = PreviewData.PRIVATE_SERIAL,
            isLocked = false,
            isHiddenWhenLocked = null,
            entries = listOf(vault),
        )
        index.current.value = PreviewData.index.copy(privateSpace = unlocked)
        val viewModel = started()
        viewModel.onEvent(HomeEvent.AppOptionsRequested(vault))
        runCurrent()
        assertNotNull(viewModel.ready().optionsFor)

        index.current.value = PreviewData.index.copy(privateSpace = null)
        runCurrent()

        assertNull(viewModel.ready().optionsFor)
        assertNull(viewModel.ready().message)
    }
}
