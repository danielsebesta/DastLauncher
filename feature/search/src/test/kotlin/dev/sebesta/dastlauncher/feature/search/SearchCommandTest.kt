package dev.sebesta.dastlauncher.feature.search

import androidx.lifecycle.SavedStateHandle
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.command.SearchCommand
import dev.sebesta.dastlauncher.data.usage.InMemoryUsageStore
import dev.sebesta.dastlauncher.feature.search.data.PrivateSpaceSearchOpener
import dev.sebesta.dastlauncher.feature.search.fakes.FakeActiveFocusMode
import dev.sebesta.dastlauncher.feature.search.fakes.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.search.fakes.FakeAppLauncher
import dev.sebesta.dastlauncher.feature.search.fakes.FakeAppSettingsOpener
import dev.sebesta.dastlauncher.feature.search.fakes.FakeBannerSource
import dev.sebesta.dastlauncher.feature.search.fakes.FakeChipRunner
import dev.sebesta.dastlauncher.feature.search.fakes.FakeContactOpener
import dev.sebesta.dastlauncher.feature.search.fakes.FakeContactPhotoLoader
import dev.sebesta.dastlauncher.feature.search.fakes.FakeLauncherSettingsOpener
import dev.sebesta.dastlauncher.feature.search.fakes.FakeMenuEngines
import dev.sebesta.dastlauncher.feature.search.fakes.FakePrivateSpaceSettingsOpener
import dev.sebesta.dastlauncher.feature.search.fakes.FakeResultCopier
import dev.sebesta.dastlauncher.feature.search.fakes.FakeSearchEngine
import dev.sebesta.dastlauncher.feature.search.fakes.FakeSearchOptionPreferences
import dev.sebesta.dastlauncher.feature.search.fakes.FakeSearchPreferences
import dev.sebesta.dastlauncher.feature.search.fakes.FakeShortcutLauncher
import dev.sebesta.dastlauncher.feature.search.fakes.FakeStoreSearch
import dev.sebesta.dastlauncher.feature.search.fakes.FakeSwipeUpSearch
import dev.sebesta.dastlauncher.feature.search.fakes.FakeSystemSettingsOpener
import dev.sebesta.dastlauncher.feature.search.fakes.FakeWebPrivacy
import dev.sebesta.dastlauncher.feature.search.fakes.RecordingUsageStore
import dev.sebesta.dastlauncher.feature.search.fakes.app
import dev.sebesta.dastlauncher.feature.search.fakes.commandResult
import dev.sebesta.dastlauncher.feature.search.fakes.indexOf
import dev.sebesta.dastlauncher.feature.search.fakes.response
import dev.sebesta.dastlauncher.feature.search.model.SearchBlock
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchCommandTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val maps = app("Maps")
    private val workMail = app("Mail", ProfileKind.Work)
    private val engine = FakeSearchEngine()
    private val index = FakeAppIndexRepository(indexOf(maps, workMail))

    private val usage = RecordingUsageStore(InMemoryUsageStore(clock = { 0L }))
    private val launcher = FakeAppLauncher()
    private val contactOpener = FakeContactOpener()
    private val shortcutLauncher = FakeShortcutLauncher()
    private val launcherSettingsOpener = FakeLauncherSettingsOpener()
    private val appSettingsOpener = FakeAppSettingsOpener()
    private val copier = FakeResultCopier()
    private val chips = FakeChipRunner()
    private val banners = FakeBannerSource()
    private val store = FakeStoreSearch()
    private val preferences = FakeSearchPreferences()
    private val options = FakeSearchOptionPreferences()
    private val engines = FakeMenuEngines()
    private val privacy = FakeWebPrivacy()
    private val swipeUp = FakeSwipeUpSearch()
    private val memory = SearchTextMemory { 0L }

    private fun TestScope.viewModel(): SearchViewModel {
        val privateSpaceOpener = PrivateSpaceSearchOpener(index, FakePrivateSpaceSettingsOpener(), backgroundScope)
        val opener = SearchOpener(
            index,
            launcher,
            contactOpener,
            shortcutLauncher,
            copier,
            chips,
            store,
            launcherSettingsOpener,
            privateSpaceOpener,
            FakeSystemSettingsOpener(),
        )
        val menu = SearchMenuHost(preferences, options, engines, privacy, swipeUp)
        val viewModel = SearchViewModel(
            engine,
            index,
            usage,
            opener,
            banners,
            store,
            memory,
            menu,
            privateSpaceOpener,
            appSettingsOpener,
            SavedStateHandle(),
            FakeContactPhotoLoader,
            FakeActiveFocusMode(),
            { flowOf(AppActivity()) },
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return viewModel
    }

    private val SearchViewModel.state get() = uiState.value

    private fun SearchViewModel.type(text: String) = onEvent(SearchEvent.TextChanged(text))

    private fun SearchViewModel.enter() = onEvent(SearchEvent.EnterPressed)

    private fun SearchViewModel.rowsOf(source: SearchSource): List<SearchRow> =
        (state.body as SearchBody.Results).blocks.filterIsInstance<SearchBlock.Rows>()
            .first { it.source == source }
            .rows

    private suspend fun answer(
        text: String,
        source: SearchSource,
        vararg results: SearchResult,
        best: SearchResult? = null,
    ) = engine.run(text).emit(response(text, mapOf(source to results.toList()), bestMatch = best))

    @Test
    fun `a command row shows and asks before it runs`() = runTest {
        val viewModel = viewModel()
        viewModel.type("/settings")
        val hit = commandResult(SearchCommand.OpenSettings)
        answer("/settings", SearchSource.Commands, hit, best = hit)

        val row = viewModel.rowsOf(SearchSource.Commands).single() as SearchRow.Command
        assertEquals(SearchCommand.OpenSettings, row.command)
        assertEquals(row.key, viewModel.state.bestMatchKey)
        assertNull(viewModel.state.pendingCommand)

        viewModel.onEvent(SearchEvent.CommandClicked(SearchCommand.OpenSettings))

        assertEquals(SearchCommand.OpenSettings, viewModel.state.pendingCommand)
        assertFalse(viewModel.state.closeRequested)

        viewModel.onEvent(SearchEvent.CommandCancelled)

        assertNull(viewModel.state.pendingCommand)
        assertFalse(viewModel.state.closeRequested)
        assertEquals(0, launcherSettingsOpener.opened)
    }

    @Test
    fun `Enter on a command asks for confirmation instead of opening it`() = runTest {
        val viewModel = viewModel()
        viewModel.type("/rail")
        val hit = commandResult(SearchCommand.ToggleRail)
        answer("/rail", SearchSource.Commands, hit, best = hit)

        viewModel.enter()

        assertEquals(SearchCommand.ToggleRail, viewModel.state.pendingCommand)
        assertFalse(viewModel.state.closeRequested)
    }

    @Test
    fun `confirming a command hands it to the host and closes search`() = runTest {
        val viewModel = viewModel()
        val received = mutableListOf<SearchCommand>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.confirmedCommands.collect { received += it }
        }
        viewModel.type("/settings")
        val hit = commandResult(SearchCommand.OpenSettings)
        answer("/settings", SearchSource.Commands, hit, best = hit)
        viewModel.enter()

        viewModel.onEvent(SearchEvent.CommandConfirmed(SearchCommand.OpenSettings))
        testScheduler.advanceUntilIdle()

        assertEquals(listOf(SearchCommand.OpenSettings), received)
        assertNull(viewModel.state.pendingCommand)
        assertTrue(viewModel.state.closeRequested)
        assertEquals("", viewModel.state.text)
        assertEquals(0, launcherSettingsOpener.opened)
    }
}
