package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.search.apps.usageKey
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import dev.sebesta.dastlauncher.data.usage.InMemoryUsageStore
import dev.sebesta.dastlauncher.feature.search.data.PrivateSpaceSearchOpener
import dev.sebesta.dastlauncher.feature.search.fakes.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.search.fakes.FakeAppLauncher
import dev.sebesta.dastlauncher.feature.search.fakes.FakeBannerSource
import dev.sebesta.dastlauncher.feature.search.fakes.FakeChipRunner
import dev.sebesta.dastlauncher.feature.search.fakes.FakeContactOpener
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
import dev.sebesta.dastlauncher.feature.search.fakes.FakeWebPrivacy
import dev.sebesta.dastlauncher.feature.search.fakes.RecordingUsageStore
import dev.sebesta.dastlauncher.feature.search.fakes.app
import dev.sebesta.dastlauncher.feature.search.fakes.indexOf
import dev.sebesta.dastlauncher.feature.search.fakes.response
import dev.sebesta.dastlauncher.feature.search.fakes.webResult
import dev.sebesta.dastlauncher.feature.search.fakes.webResultNone
import dev.sebesta.dastlauncher.feature.search.model.ActionChip
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

/** The field menu and the privacy note, as the search screen sees them. */
@OptIn(ExperimentalCoroutinesApi::class)
class SearchMenuViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val engine = FakeSearchEngine()
    private val index = FakeAppIndexRepository(indexOf(app("Maps")))
    private val usage = RecordingUsageStore(InMemoryUsageStore(clock = { 0L }))
    private val chips = FakeChipRunner()
    private val options = FakeSearchOptionPreferences()
    private val engines = FakeMenuEngines()
    private val privacy = FakeWebPrivacy()
    private val swipeUp = FakeSwipeUpSearch()

    private fun TestScope.viewModel(): SearchViewModel {
        val opener = SearchOpener(
            index,
            FakeAppLauncher(),
            FakeContactOpener(),
            FakeShortcutLauncher(),
            FakeResultCopier(),
            chips,
            FakeStoreSearch(),
            FakeLauncherSettingsOpener(),
            PrivateSpaceSearchOpener(index, FakePrivateSpaceSettingsOpener(), backgroundScope),
        )
        val menu = SearchMenuHost(FakeSearchPreferences(), options, engines, privacy, swipeUp)
        val viewModel = SearchViewModel(
            engine,
            index,
            usage,
            opener,
            FakeBannerSource(),
            FakeStoreSearch(),
            SearchTextMemory { 0L },
            menu,
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return viewModel
    }

    private val SearchViewModel.state get() = uiState.value

    private fun SearchViewModel.type(text: String) = onEvent(SearchEvent.TextChanged(text))

    private fun SearchViewModel.enter() = onEvent(SearchEvent.EnterPressed)

    @Test
    fun `a menu change is written and shown`() = runTest {
        val viewModel = viewModel()

        viewModel.onEvent(SearchEvent.MenuChange.Contacts(false))
        viewModel.onEvent(SearchEvent.MenuChange.Calculator(false))
        viewModel.onEvent(SearchEvent.MenuChange.Suggestions(false))
        viewModel.onEvent(SearchEvent.MenuChange.SwipeUp(false))
        viewModel.onEvent(SearchEvent.MenuChange.Engine("ecosia"))

        assertFalse(options.contacts.value)
        assertFalse(options.calculator.value)
        assertFalse(options.emptyFieldSuggestions.value)
        assertFalse(swipeUp.opens.value)
        assertEquals("ecosia", engines.chosen.value.id)
        assertFalse(viewModel.state.menu.contacts)
        assertFalse(viewModel.state.menu.calculator)
        assertFalse(viewModel.state.menu.suggestions)
        assertFalse(viewModel.state.menu.swipeUpToSearch)
        assertEquals("ecosia", viewModel.state.menu.engineId)
    }

    @Test
    fun `empty-field suggestions stay hidden when the option is off`() = runTest {
        val camera = app("Camera")
        index.index.value = indexOf(camera)
        usage.recordOpen(camera.usageKey()!!)
        options.emptyFieldSuggestions.value = false

        val viewModel = viewModel()

        assertEquals(emptyList<SearchRow>(), (viewModel.state.body as SearchBody.Idle).suggestions)
    }

    @Test
    fun `web search waits for the privacy note and then sends`() = runTest {
        privacy.acknowledged.value = emptySet()
        val viewModel = viewModel()
        viewModel.type("cats")
        val web = webResult("cats")
        engine.run("cats").emit(response("cats", bestMatch = web))

        viewModel.enter()

        assertTrue(chips.run.isEmpty())
        assertFalse(viewModel.state.closeRequested)
        assertEquals("duckduckgo", viewModel.state.privacyNote?.engineId)

        viewModel.onEvent(SearchEvent.PrivacyNoteConfirmed)

        assertEquals(1, chips.run.size)
        assertTrue(viewModel.state.closeRequested)
        assertNull(viewModel.state.privacyNote)
        assertTrue("duckduckgo" in privacy.acknowledged.value)

        val again = viewModel()
        again.type("cats")
        engine.run("cats").emit(response("cats", bestMatch = web))
        again.enter()

        assertEquals(2, chips.run.size)
        assertNull(again.state.privacyNote)
    }

    @Test
    fun `cancel keeps the typed text on the device`() = runTest {
        privacy.acknowledged.value = emptySet()
        val viewModel = viewModel()
        viewModel.type("cats")
        engine.run("cats").emit(response("cats", bestMatch = webResult("cats")))

        viewModel.onEvent(
            SearchEvent.ChipClicked(
                ActionChip.Web("duckduckgo", "DuckDuckGo", "cats", "https://duckduckgo.com/?q=cats"),
            ),
        )

        assertTrue(chips.run.isEmpty())
        viewModel.onEvent(SearchEvent.PrivacyNoteDismissed)

        assertNull(viewModel.state.privacyNote)
        assertTrue(chips.run.isEmpty())
        assertTrue(privacy.acknowledged.value.isEmpty())
    }

    @Test
    fun `the none engine never sends and never asks`() = runTest {
        privacy.acknowledged.value = setOf(WebEngine.None.id)
        val viewModel = viewModel()
        viewModel.type("cats")
        engine.run("cats").emit(response("cats", bestMatch = webResultNone()))

        viewModel.enter()
        viewModel.onEvent(
            SearchEvent.ChipClicked(ActionChip.Web(WebEngine.None.id, "None", "cats", null)),
        )

        assertTrue(chips.run.isEmpty())
        assertNull(viewModel.state.privacyNote)
        assertFalse(viewModel.state.closeRequested)
    }
}
