package dev.sebesta.dastlauncher.feature.search

import androidx.lifecycle.SavedStateHandle
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.search.Availability
import dev.sebesta.dastlauncher.data.search.ContactsPermission
import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.apps.usageKey
import dev.sebesta.dastlauncher.data.search.match.MatchTier
import dev.sebesta.dastlauncher.data.search.tools.ConversionLine
import dev.sebesta.dastlauncher.data.search.typed.TypedAction
import dev.sebesta.dastlauncher.data.search.typed.TypedValue
import dev.sebesta.dastlauncher.data.usage.InMemoryUsageStore
import dev.sebesta.dastlauncher.data.usage.UsageKey
import dev.sebesta.dastlauncher.data.usage.UsageKind
import dev.sebesta.dastlauncher.feature.search.data.PrivateSpaceSearchOpener
import dev.sebesta.dastlauncher.feature.search.fakes.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.search.fakes.FakeAppLauncher
import dev.sebesta.dastlauncher.feature.search.fakes.FakeAppSettingsOpener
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
import dev.sebesta.dastlauncher.feature.search.fakes.FakeSystemSettingsOpener
import dev.sebesta.dastlauncher.feature.search.fakes.FakeWebPrivacy
import dev.sebesta.dastlauncher.feature.search.fakes.RecordingUsageStore
import dev.sebesta.dastlauncher.feature.search.fakes.WORK_SERIAL
import dev.sebesta.dastlauncher.feature.search.fakes.app
import dev.sebesta.dastlauncher.feature.search.fakes.appResult
import dev.sebesta.dastlauncher.feature.search.fakes.booleanCalculation
import dev.sebesta.dastlauncher.feature.search.fakes.calculation
import dev.sebesta.dastlauncher.feature.search.fakes.contactResult
import dev.sebesta.dastlauncher.feature.search.fakes.conversion
import dev.sebesta.dastlauncher.feature.search.fakes.duckDuckGo
import dev.sebesta.dastlauncher.feature.search.fakes.failedCalculation
import dev.sebesta.dastlauncher.feature.search.fakes.indexOf
import dev.sebesta.dastlauncher.feature.search.fakes.response
import dev.sebesta.dastlauncher.feature.search.fakes.settingsResult
import dev.sebesta.dastlauncher.feature.search.fakes.shortcutResult
import dev.sebesta.dastlauncher.feature.search.fakes.typedValue
import dev.sebesta.dastlauncher.feature.search.fakes.webResult
import dev.sebesta.dastlauncher.feature.search.model.ActionChip
import dev.sebesta.dastlauncher.feature.search.model.FieldTextRequest
import dev.sebesta.dastlauncher.feature.search.model.SearchBanner
import dev.sebesta.dastlauncher.feature.search.model.SearchBlock
import dev.sebesta.dastlauncher.feature.search.model.SearchMessage
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.model.StoreApp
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

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    private companion object {
        const val NANOS_PER_MILLI = 1_000_000L
    }

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val maps = app("Maps")
    private val workMail = app("Mail", ProfileKind.Work)
    private val engine = FakeSearchEngine()
    private val index = FakeAppIndexRepository(indexOf(maps, workMail))

    // Frozen clock: wall-clock decay could push a fixture score just below its usage-level bound mid-test.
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
    private var now = 0L
    private val memory = SearchTextMemory { now }

    private fun TestScope.viewModel(): SearchViewModel {
        val opener = SearchOpener(
            index,
            launcher,
            contactOpener,
            shortcutLauncher,
            copier,
            chips,
            store,
            launcherSettingsOpener,
            PrivateSpaceSearchOpener(index, FakePrivateSpaceSettingsOpener(), backgroundScope),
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
            PrivateSpaceSearchOpener(index, FakePrivateSpaceSettingsOpener(), backgroundScope),
            appSettingsOpener,
            SavedStateHandle(),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return viewModel
    }

    private val SearchViewModel.state get() = uiState.value

    private fun SearchViewModel.type(text: String) = onEvent(SearchEvent.TextChanged(text))

    private fun SearchViewModel.enter() = onEvent(SearchEvent.EnterPressed)

    private fun SearchViewModel.appRows(): List<SearchRow> =
        (state.body as SearchBody.Results).blocks.filterIsInstance<SearchBlock.Rows>().single().rows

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
    fun `empty text shows the hint and Enter does nothing`() = runTest {
        val viewModel = viewModel()
        assertEquals(SearchBody.Idle(), viewModel.state.body)
        viewModel.enter()
        assertTrue(launcher.started.isEmpty() && chips.run.isEmpty() && copier.copied.isEmpty())
        assertFalse(viewModel.state.closeRequested)
    }

    @Test
    fun `empty text suggests apps used before, most used first, without apps that cannot open`() = runTest {
        val camera = app("Camera")
        val suspended = app("Frozen").copy(isSuspended = true)
        val hidden = app("Hidden").copy(hiddenLevel = HiddenLevel.Never)
        index.index.value = indexOf(maps, camera, suspended, hidden)
        repeat(3) { usage.recordOpen(camera.usageKey()!!) }
        usage.recordOpen(maps.usageKey()!!)
        usage.recordOpen(suspended.usageKey()!!)
        usage.recordOpen(hidden.usageKey()!!)

        val suggestions = (viewModel().state.body as SearchBody.Idle).suggestions
        assertEquals(listOf("Camera", "Maps"), suggestions.map { it.label })
    }

    @Test
    fun `results are matched to index entries and the best match is marked`() = runTest {
        val viewModel = viewModel()
        viewModel.type("ma")
        val hit = appResult(maps)
        answer("ma", SearchSource.Apps, hit, best = hit)

        val state = viewModel.state
        val rows = viewModel.appRows()
        assertEquals(listOf("Maps"), rows.map { (it as SearchRow.App).label })
        assertEquals(rows.single().key, state.bestMatchKey)
        assertEquals(listOf(SearchSource.Apps), state.filters)
        assertEquals(listOf("web:duckduckgo"), state.chips.map { it.key })
    }

    @Test
    fun `a keystroke cancels the previous run and its late answer is never shown`() = runTest {
        val viewModel = viewModel()
        viewModel.type("m")
        viewModel.type("ma")

        assertEquals(listOf("m", "ma"), engine.started.filter { it.isNotEmpty() })
        assertEquals(listOf("m"), engine.cancelled.filter { it.isNotEmpty() })

        val stale = appResult(workMail)
        answer("m", SearchSource.Apps, stale, best = stale)
        val fresh = appResult(maps)
        answer("ma", SearchSource.Apps, fresh, best = fresh)

        assertEquals(listOf("Maps"), viewModel.appRows().map { (it as SearchRow.App).label })
    }

    @Test
    fun `Enter launches the best match app in its own profile, records it and closes search`() = runTest {
        val viewModel = viewModel()
        viewModel.type("mai")
        val hit = appResult(workMail)
        answer("mai", SearchSource.Apps, hit, best = hit)

        viewModel.enter()

        assertEquals(listOf(workMail.id), launcher.started)
        assertEquals(WORK_SERIAL, launcher.started.single().profileSerial)
        assertEquals(listOf(workMail.id), index.launched)
        assertEquals(listOf(workMail.usageKey()!!), usage.opened)
        assertTrue(viewModel.state.closeRequested)
        assertEquals("", viewModel.state.text)
    }

    @Test
    fun `tapping an app row launches it the same way`() = runTest {
        val viewModel = viewModel()
        viewModel.type("ma")
        val row = SearchRow.App(maps.id, "Maps", ProfileKind.Personal, Availability.Available)
        viewModel.onEvent(SearchEvent.AppClicked(row))

        assertEquals(listOf(maps.id), launcher.started)
        assertEquals(listOf(maps.id), index.launched)
        assertEquals(listOf(maps.usageKey()!!), usage.opened)
    }

    @Test
    fun `an app that cannot start keeps search open with a message and rechecks the package`() = runTest {
        launcher.succeeds = false
        val viewModel = viewModel()
        viewModel.type("ma")
        val hit = appResult(maps)
        answer("ma", SearchSource.Apps, hit, best = hit)

        viewModel.enter()

        assertEquals(SearchMessage.AppUnavailable("Maps"), viewModel.state.message)
        assertEquals(listOf(maps.id.packageName to maps.id.profileSerial), index.rechecked)
        assertTrue(index.launched.isEmpty() && usage.opened.isEmpty())
        assertFalse(viewModel.state.closeRequested)
        viewModel.onEvent(SearchEvent.MessageShown)
        assertNull(viewModel.state.message)
    }

    @Test
    fun `Enter pressed before the best match is decided acts once, when it is decided`() = runTest {
        val viewModel = viewModel()
        viewModel.type("ma")
        val hit = appResult(maps, MatchTier.Substring)
        engine.run("ma").emit(response("ma", mapOf(SearchSource.Apps to listOf(hit)), bestMatch = null, final = false))

        viewModel.enter()
        assertTrue(launcher.started.isEmpty())

        answer("ma", SearchSource.Apps, hit, best = hit)
        assertEquals(listOf(maps.id), launcher.started)

        answer("ma", SearchSource.Apps, hit, best = hit)
        assertEquals(1, launcher.started.size)
    }

    @Test
    fun `an Enter that waited for one text does not act on the next`() = runTest {
        val viewModel = viewModel()
        viewModel.type("ma")
        engine.run("ma").emit(response("ma", bestMatch = null, final = false))
        viewModel.enter()

        viewModel.type("map")
        val hit = appResult(maps)
        answer("map", SearchSource.Apps, hit, best = hit)

        assertTrue(launcher.started.isEmpty())
    }

    @Test
    fun `with no match Enter searches the web with the default engine`() = runTest {
        val viewModel = viewModel()
        viewModel.type("žluťoučký kůň")
        val web = webResult("žluťoučký kůň")
        engine.run("žluťoučký kůň").emit(response("žluťoučký kůň", bestMatch = web))

        assertEquals(SearchBody.NoResults, viewModel.state.body)
        assertEquals("web:duckduckgo", viewModel.state.bestMatchKey)

        viewModel.enter()

        assertEquals(
            listOf<ActionChip>(ActionChip.Web("duckduckgo", duckDuckGo.name, "žluťoučký kůň", web.url)),
            chips.run,
        )
        assertTrue(viewModel.state.closeRequested)
    }

    @Test
    fun `a web search that no app can open keeps search open with a message`() = runTest {
        chips.succeeds = false
        val viewModel = viewModel()
        viewModel.type("abc")
        engine.run("abc").emit(response("abc", bestMatch = webResult("abc")))

        viewModel.enter()

        assertEquals(SearchMessage.NothingCanOpen, viewModel.state.message)
        assertFalse(viewModel.state.closeRequested)
    }

    @Test
    fun `Enter on a calculation copies the result and keeps search open`() = runTest {
        val viewModel = viewModel()
        viewModel.type("200 + 15%")
        val result = calculation("200 + 15%", "230")
        answer("200 + 15%", SearchSource.Tools, result, best = result)

        assertEquals(SearchRow.CALCULATOR_KEY, viewModel.state.bestMatchKey)
        viewModel.enter()

        assertEquals(listOf("230"), copier.copied)
        assertFalse(viewModel.state.closeRequested)
        assertNull(viewModel.state.message)
    }

    @Test
    fun `Enter on a boolean calculation copies its word and keeps search open`() = runTest {
        val viewModel = viewModel()
        viewModel.type("1 < 2")
        val result = booleanCalculation("1 < 2", true)
        answer("1 < 2", SearchSource.Tools, result, best = result)

        assertEquals(SearchRow.CALCULATOR_KEY, viewModel.state.bestMatchKey)
        viewModel.enter()

        assertEquals(listOf("true"), copier.copied)
        assertFalse(viewModel.state.closeRequested)
    }

    @Test
    fun `where the system gives no copy confirmation, copying says Copied`() = runTest {
        copier.needsMessage = true
        val viewModel = viewModel()
        viewModel.type("1+1")
        viewModel.onEvent(SearchEvent.ResultCopied("2"))

        assertEquals(SearchMessage.Copied, viewModel.state.message)
    }

    @Test
    fun `a calculation that failed has nothing to open`() = runTest {
        val viewModel = viewModel()
        viewModel.type("5/0")
        val result = failedCalculation("5/0")
        answer("5/0", SearchSource.Tools, result, best = result)

        assertNull(viewModel.state.bestMatchKey)
        viewModel.enter()

        assertTrue(copier.copied.isEmpty())
    }

    @Test
    fun `Enter on a conversion copies the first number`() = runTest {
        val viewModel = viewModel()
        viewModel.type("5 km to mi")
        val result = conversion("5 km", ConversionLine("3.10686", "mi"))
        answer("5 km to mi", SearchSource.Tools, result, best = result)

        viewModel.enter()

        assertEquals(listOf("3.10686"), copier.copied)
    }

    @Test
    fun `Enter on a typed phone number runs its first action`() = runTest {
        val viewModel = viewModel()
        viewModel.type("777 123 456")
        val number = TypedValue.PhoneNumber("777 123 456")
        val typed = typedValue(number)
        engine.run("777 123 456").emit(
            response("777 123 456", chips = listOf(typed, webResult("777 123 456")), bestMatch = typed),
        )

        assertEquals(
            listOf("typed:Call", "typed:Message", "typed:AddContact", "web:duckduckgo"),
            viewModel.state.chips.map { it.key },
        )
        viewModel.enter()

        assertEquals(listOf<ActionChip>(ActionChip.Typed(TypedAction.Call, number)), chips.run)
    }

    @Test
    fun `show all selects a filter that shows the whole block, and clearing the text resets it`() = runTest {
        val many = (1..8).map { app("Map $it") }
        index.index.value = indexOf(*many.toTypedArray())
        val viewModel = viewModel()
        viewModel.type("map")
        answer("map", SearchSource.Apps, *many.map { appResult(it) }.toTypedArray())

        fun block() = (viewModel.state.body as SearchBody.Results).blocks.filterIsInstance<SearchBlock.Rows>().single()
        assertEquals(6, block().rows.size)
        assertEquals(2, block().hiddenCount)

        viewModel.onEvent(SearchEvent.FilterSelected(SearchSource.Apps))
        assertEquals(8, block().rows.size)
        assertEquals(SearchSource.Apps, viewModel.state.selectedFilter)

        viewModel.type("")
        assertNull(viewModel.state.selectedFilter)
    }

    @Test
    fun `a card shows once the text is long enough for its source, and its buttons reach the source`() = runTest {
        banners.banners.value = listOf(SearchBanner.Contacts)
        val viewModel = viewModel()
        viewModel.type("p")
        engine.run("p").emit(response("p"))
        assertEquals(SearchBody.NoResults, viewModel.state.body)

        viewModel.type("pe")
        engine.run("pe").emit(response("pe"))
        val blocks = (viewModel.state.body as SearchBody.Results).blocks
        assertEquals(listOf(SearchBlock.Banner(SearchBanner.Contacts)), blocks)

        viewModel.onEvent(SearchEvent.BannerConfirmed(SearchBanner.Contacts))
        viewModel.onEvent(SearchEvent.BannerDismissed(SearchBanner.Contacts))
        assertEquals(listOf(SearchBanner.Contacts), banners.confirmed)
        assertEquals(listOf(SearchBanner.Contacts), banners.dismissed)
    }

    @Test
    fun `the first read of the app index shows a loading row, not no results`() = runTest {
        index.index.value = AppIndex.Loading
        val viewModel = viewModel()
        viewModel.type("ma")
        engine.run("ma").emit(response("ma"))

        assertEquals(SearchBody.Results(emptyList(), appsLoading = true), viewModel.state.body)
    }

    @Test
    fun `a contact row opens the contact, records the opening and closes search`() = runTest {
        val viewModel = viewModel()
        viewModel.type("petr")
        val hit = contactResult("Petr Novák", "777 123 456")
        answer("petr", SearchSource.Contacts, hit, best = hit)

        val row = viewModel.rowsOf(SearchSource.Contacts).single() as SearchRow.Contact
        assertEquals("777 123 456", row.number)
        viewModel.onEvent(SearchEvent.ContactClicked(row))

        assertEquals(listOf("content://com.android.contacts/contacts/lookup/petr/1"), contactOpener.opened)
        assertEquals(listOf(UsageKey(UsageKind.Contact, "petr")), usage.opened)
        assertTrue(viewModel.state.closeRequested)
    }

    @Test
    fun `Enter on a contact opens it when no app matches`() = runTest {
        val viewModel = viewModel()
        viewModel.type("petr")
        val hit = contactResult("Petr Novák")
        answer("petr", SearchSource.Contacts, hit, best = hit)

        viewModel.enter()

        assertEquals(1, contactOpener.opened.size)
        assertTrue(launcher.started.isEmpty())
    }

    @Test
    fun `a contact that no app can open keeps search open with a message`() = runTest {
        contactOpener.succeeds = false
        val viewModel = viewModel()
        viewModel.type("petr")
        val hit = contactResult("Petr Novák")
        answer("petr", SearchSource.Contacts, hit, best = hit)

        viewModel.enter()

        assertEquals(SearchMessage.NothingCanOpen, viewModel.state.message)
        assertFalse(viewModel.state.closeRequested)
        assertTrue(usage.opened.isEmpty())
    }

    @Test
    fun `a shortcut row starts the shortcut and records it under its own kind`() = runTest {
        val viewModel = viewModel()
        viewModel.type("comp")
        val hit = shortcutResult("Compose", "Mail")
        answer("comp", SearchSource.Shortcuts, hit, best = hit)

        val row = viewModel.rowsOf(SearchSource.Shortcuts).single() as SearchRow.Shortcut
        assertEquals("Mail", row.appLabel)
        viewModel.onEvent(SearchEvent.ShortcutClicked(row))

        assertEquals(listOf("0|com.example.mail|compose"), shortcutLauncher.started)
        assertEquals(listOf(UsageKey(UsageKind.Shortcut, "0|com.example.mail|compose")), usage.opened)
        assertTrue(viewModel.state.closeRequested)
    }

    @Test
    fun `a shortcut that no longer starts keeps search open with a message`() = runTest {
        shortcutLauncher.succeeds = false
        val viewModel = viewModel()
        viewModel.type("comp")
        val hit = shortcutResult("Compose", "Mail")
        answer("comp", SearchSource.Shortcuts, hit, best = hit)

        viewModel.enter()

        assertEquals(SearchMessage.NothingCanOpen, viewModel.state.message)
        assertFalse(viewModel.state.closeRequested)
        assertTrue(usage.opened.isEmpty())
    }

    @Test
    fun `the settings entry shows as its own row and Enter opens settings`() = runTest {
        val viewModel = viewModel()
        viewModel.type("settings")
        val hit = settingsResult()
        answer("settings", SearchSource.Settings, hit, best = hit)

        val state = viewModel.state
        val row = viewModel.rowsOf(SearchSource.Settings).single() as SearchRow.Settings
        assertEquals("DastLauncher settings", row.label)
        assertEquals(row.key, state.bestMatchKey)
        assertEquals(listOf(SearchSource.Settings), state.filters)

        viewModel.enter()

        assertEquals(1, launcherSettingsOpener.opened)
        assertEquals(listOf(UsageKey(UsageKind.Setting, row.id)), usage.opened)
        assertTrue(viewModel.state.closeRequested)
        assertTrue(launcher.started.isEmpty())
    }

    @Test
    fun `tapping the settings row opens settings the same way`() = runTest {
        val viewModel = viewModel()
        viewModel.type("nastaveni")
        val hit = settingsResult()
        answer("nastaveni", SearchSource.Settings, hit, best = hit)

        val row = viewModel.rowsOf(SearchSource.Settings).single() as SearchRow.Settings
        viewModel.onEvent(SearchEvent.SettingsClicked(row))

        assertEquals(1, launcherSettingsOpener.opened)
        assertEquals(listOf(UsageKey(UsageKind.Setting, row.id)), usage.opened)
        assertTrue(viewModel.state.closeRequested)
    }

    @Test
    fun `settings that cannot open keep search open with a message`() = runTest {
        launcherSettingsOpener.succeeds = false
        val viewModel = viewModel()
        viewModel.type("settings")
        val hit = settingsResult()
        answer("settings", SearchSource.Settings, hit, best = hit)

        viewModel.enter()

        assertEquals(1, launcherSettingsOpener.opened)
        assertEquals(SearchMessage.NothingCanOpen, viewModel.state.message)
        assertFalse(viewModel.state.closeRequested)
        assertTrue(usage.opened.isEmpty())
    }

    @Test
    fun `no settings row without a matching answer, and none among the suggestions`() = runTest {
        usage.recordOpen(maps.usageKey()!!)
        val viewModel = viewModel()
        assertEquals(
            listOf("Maps"),
            (viewModel.state.body as SearchBody.Idle).suggestions.map { it.label },
        )

        viewModel.type("xyzzy")
        engine.run("xyzzy").emit(response("xyzzy"))

        assertEquals(SearchBody.NoResults, viewModel.state.body)
        assertEquals(0, launcherSettingsOpener.opened)
    }

    @Test
    fun `a card's Allow asks the screen for the permission its source needs`() = runTest {
        banners.banners.value = listOf(SearchBanner.Contacts)
        val viewModel = viewModel()

        viewModel.onEvent(SearchEvent.BannerConfirmed(SearchBanner.Contacts))
        assertEquals(ContactsPermission.PERMISSION, viewModel.state.permissionToAsk)

        viewModel.onEvent(SearchEvent.PermissionAnswered)
        assertNull(viewModel.state.permissionToAsk)
        assertEquals(1, banners.refreshed)
    }

    @Test
    fun `coming back to the front reads the sources again`() = runTest {
        val viewModel = viewModel()

        viewModel.onEvent(SearchEvent.Resumed)

        assertEquals(1, banners.refreshed)
    }

    @Test
    fun `closing keeps the text, and the screen confirms the close`() = runTest {
        val viewModel = viewModel()
        viewModel.type("ma")
        viewModel.onEvent(SearchEvent.CloseRequested)
        assertTrue(viewModel.state.closeRequested)
        assertEquals("ma", viewModel.state.text)

        viewModel.onEvent(SearchEvent.CloseHandled)
        assertFalse(viewModel.state.closeRequested)
    }

    @Test
    fun `the store row shows for typed text and hides without text`() = runTest {
        val viewModel = viewModel()
        assertNull(viewModel.state.store)
        viewModel.type("maps")
        assertEquals(StoreApp("Play Store"), viewModel.state.store)
    }

    @Test
    fun `the store row is hidden when no store resolves and returns when one appears`() = runTest {
        store.store = null
        val viewModel = viewModel()
        viewModel.type("maps")
        assertNull(viewModel.state.store)
        store.store = StoreApp(null)
        viewModel.onEvent(SearchEvent.Resumed)
        assertEquals(StoreApp(null), viewModel.state.store)
    }

    @Test
    fun `tapping the store row opens the store with the text and closes search`() = runTest {
        val viewModel = viewModel()
        viewModel.type("maps")
        viewModel.onEvent(SearchEvent.StoreSearchClicked("maps"))
        assertEquals(listOf("maps"), store.opened)
        assertTrue(viewModel.state.closeRequested)
    }

    @Test
    fun `a store that cannot open keeps search open and says so`() = runTest {
        store.succeeds = false
        val viewModel = viewModel()
        viewModel.type("maps")
        viewModel.onEvent(SearchEvent.StoreSearchClicked("maps"))
        assertFalse(viewModel.state.closeRequested)
        assertEquals(SearchMessage.NothingCanOpen, viewModel.state.message)
    }

    @Test
    fun `search opens with the character a hardware key typed`() = runTest {
        val viewModel = viewModel()

        viewModel.onEvent(SearchEvent.Opened("k"))

        assertEquals("k", viewModel.state.text)
        assertEquals(FieldTextRequest("k"), viewModel.state.fieldText)
        assertEquals(listOf("k"), engine.started.filter { it.isNotEmpty() })
    }

    @Test
    fun `closing without opening keeps the text for the next open within thirty seconds`() = runTest {
        val viewModel = viewModel()
        viewModel.type("ma")
        viewModel.onEvent(SearchEvent.CloseRequested)
        now += NANOS_PER_MILLI * 29_000

        val reopened = viewModel()
        reopened.onEvent(SearchEvent.Opened(""))

        assertEquals("ma", reopened.state.text)
        assertEquals(FieldTextRequest("ma", selectAll = true), reopened.state.fieldText)
    }

    @Test
    fun `thirty seconds after closing, search opens empty`() = runTest {
        val viewModel = viewModel()
        viewModel.type("ma")
        viewModel.onEvent(SearchEvent.CloseRequested)
        now += NANOS_PER_MILLI * 30_000

        val reopened = viewModel()
        reopened.onEvent(SearchEvent.Opened(""))

        assertEquals("", reopened.state.text)
        assertNull(reopened.state.fieldText)
    }

    @Test
    fun `a text that search opened with is not kept for the next open`() = runTest {
        val viewModel = viewModel()
        viewModel.type("mai")
        val hit = appResult(workMail)
        answer("mai", SearchSource.Apps, hit, best = hit)
        viewModel.enter()

        val reopened = viewModel()
        reopened.onEvent(SearchEvent.Opened(""))

        assertEquals("", reopened.state.text)
        assertNull(reopened.state.fieldText)
    }

    @Test
    fun `with auto-launch on, the only matching app opens without Enter`() = runTest {
        preferences.autoLaunch.value = true
        val viewModel = viewModel()
        viewModel.type("m")
        viewModel.type("ma")
        val hit = appResult(maps)

        answer("ma", SearchSource.Apps, hit, best = hit)

        assertEquals(listOf(maps.id), launcher.started)
        assertEquals(listOf(maps.usageKey()!!), usage.opened)
        assertEquals("Maps", viewModel.state.opening)
        assertTrue(viewModel.state.closeRequested)
    }

    @Test
    fun `auto-launch is off until the user turns it on`() = runTest {
        val viewModel = viewModel()
        viewModel.type("m")
        viewModel.type("ma")
        val hit = appResult(maps)

        answer("ma", SearchSource.Apps, hit, best = hit)

        assertTrue(launcher.started.isEmpty())
        assertFalse(viewModel.state.closeRequested)
    }

    @Test
    fun `auto-launch waits when two apps match`() = runTest {
        preferences.autoLaunch.value = true
        val viewModel = viewModel()
        viewModel.type("m")
        viewModel.type("ma")

        answer("ma", SearchSource.Apps, appResult(maps), appResult(workMail))

        assertTrue(launcher.started.isEmpty())
    }

    @Test
    fun `restored text never auto-launches`() = runTest {
        preferences.autoLaunch.value = true
        memory.remember("ma")
        val viewModel = viewModel()
        viewModel.onEvent(SearchEvent.Opened(""))

        answer("ma", SearchSource.Apps, appResult(maps), best = appResult(maps))

        assertEquals("ma", viewModel.state.text)
        assertTrue(launcher.started.isEmpty())
    }

    @Test
    fun `Enter on a web result hands the text to the browser at once`() = runTest {
        val viewModel = viewModel()
        viewModel.type("abc")
        engine.run("abc").emit(response("abc", bestMatch = webResult("abc")))

        viewModel.enter()

        assertEquals(1, chips.run.size)
        assertTrue(viewModel.state.closeRequested)
    }
}
