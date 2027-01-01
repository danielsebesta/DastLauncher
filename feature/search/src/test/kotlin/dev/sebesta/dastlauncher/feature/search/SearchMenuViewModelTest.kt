package dev.sebesta.dastlauncher.feature.search

import androidx.lifecycle.SavedStateHandle
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.search.WebResult
import dev.sebesta.dastlauncher.data.search.apps.usageKey
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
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
import dev.sebesta.dastlauncher.feature.search.fakes.indexOf
import dev.sebesta.dastlauncher.feature.search.fakes.response
import dev.sebesta.dastlauncher.feature.search.fakes.webResult
import dev.sebesta.dastlauncher.feature.search.fakes.webResultNone
import dev.sebesta.dastlauncher.feature.search.model.ActionChip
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
        val privateSpaceOpener = PrivateSpaceSearchOpener(index, FakePrivateSpaceSettingsOpener(), backgroundScope)
        val opener = SearchOpener(
            index,
            FakeAppLauncher(),
            FakeContactOpener(),
            FakeShortcutLauncher(),
            FakeResultCopier(),
            chips,
            FakeStoreSearch(),
            FakeLauncherSettingsOpener(),
            privateSpaceOpener,
            FakeSystemSettingsOpener(),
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
            privateSpaceOpener,
            FakeAppSettingsOpener(),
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
        assertFalse(viewModel.state.closeRequested)
        assertTrue(viewModel.leaveAfterOpening())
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
    fun `a bang asks before it sends and a dismissal sends nothing`() = runTest {
        privacy.acknowledged.value = emptySet()
        engines.chosen.value = WebEngine.None
        val viewModel = viewModel()
        viewModel.type("!yt cats")
        val bang = webBang("cats")
        engine.run("!yt cats").emit(response("!yt cats", chips = listOf(bang), bestMatch = bang))

        viewModel.onEvent(SearchEvent.ChipClicked(youTubeChip("cats")))

        assertTrue(chips.run.isEmpty())
        assertEquals("bang:yt", viewModel.state.privacyNote?.engineId)
        assertFalse(viewModel.state.closeRequested)

        viewModel.onEvent(SearchEvent.PrivacyNoteDismissed)

        assertNull(viewModel.state.privacyNote)
        assertTrue(chips.run.isEmpty())
        assertTrue(privacy.acknowledged.value.isEmpty())
    }

    @Test
    fun `confirming a bang sends it and the next one does not ask again`() = runTest {
        privacy.acknowledged.value = emptySet()
        engines.chosen.value = WebEngine.None
        val viewModel = viewModel()
        viewModel.type("!yt cats")
        val bang = webBang("cats")
        engine.run("!yt cats").emit(response("!yt cats", chips = listOf(bang), bestMatch = bang))

        viewModel.enter()

        assertTrue(chips.run.isEmpty())
        assertEquals("bang:yt", viewModel.state.privacyNote?.engineId)

        viewModel.onEvent(SearchEvent.PrivacyNoteConfirmed)

        val sent = chips.run.single() as ActionChip.Web
        assertEquals("bang:yt", sent.engineId)
        assertEquals("YouTube", sent.engineName)
        assertEquals("https://www.youtube.com/results?search_query=cats", sent.url)
        assertFalse(viewModel.state.closeRequested)
        assertTrue(viewModel.leaveAfterOpening())
        assertNull(viewModel.state.privacyNote)
        assertTrue("bang:yt" in privacy.acknowledged.value)

        val again = viewModel()
        again.type("!yt cats")
        engine.run("!yt cats").emit(response("!yt cats", chips = listOf(bang), bestMatch = bang))
        again.enter()

        assertEquals(2, chips.run.size)
        assertNull(again.state.privacyNote)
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

    private fun webBang(query: String) = WebResult(
        WebEngine("bang:yt", "YouTube", null),
        "https://www.youtube.com/results?search_query=$query",
    )

    private fun youTubeChip(query: String) = ActionChip.Web(
        "bang:yt",
        "YouTube",
        query,
        "https://www.youtube.com/results?search_query=$query",
    )
}
