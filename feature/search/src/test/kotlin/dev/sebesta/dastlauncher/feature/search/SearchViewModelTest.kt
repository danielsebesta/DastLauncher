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

class SearchViewModelTest : SearchViewModelFixture() {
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
    fun `the rows stay until the answer for the new text replaces them at once`() = runTest {
        val viewModel = viewModel()
        viewModel.type("ma")
        val hit = appResult(maps)
        answer("ma", SearchSource.Apps, hit, best = hit)
        val before = viewModel.state

        viewModel.type("mai")
        assertEquals(before.copy(text = "mai"), viewModel.state)

        val mail = appResult(workMail)
        answer("mai", SearchSource.Apps, mail, best = mail)
        assertEquals(listOf("Mail"), viewModel.appRows().map { (it as SearchRow.App).label })
    }

    @Test
    fun `Enter before the answer for the last letter waits for it and never opens an older result`() = runTest {
        val viewModel = viewModel()
        viewModel.type("ma")
        val hit = appResult(maps)
        answer("ma", SearchSource.Apps, hit, best = hit)

        viewModel.type("mai")
        viewModel.enter()
        assertTrue(launcher.started.isEmpty())

        val mail = appResult(workMail)
        answer("mai", SearchSource.Apps, mail, best = mail)
        assertEquals(listOf(workMail.id), launcher.started)
    }

    @Test
    fun `the first letter keeps the empty view until its answer is there`() = runTest {
        val viewModel = viewModel()
        val idle = viewModel.state.body

        viewModel.type("m")
        assertEquals(idle, viewModel.state.body)

        val hit = appResult(maps)
        answer("m", SearchSource.Apps, hit, best = hit)
        assertEquals(listOf("Maps"), viewModel.appRows().map { (it as SearchRow.App).label })
    }

    @Test
    fun `the index is kept ready while search is open`() = runTest {
        val viewModel = viewModel()
        assertFalse(engine.isWarm)

        viewModel.onEvent(SearchEvent.Opened(""))
        assertTrue(engine.isWarm)

        viewModel.onEvent(SearchEvent.CloseRequested)
        assertFalse(engine.isWarm)
    }

    @Test
    fun `the typed text is never put in saved state`() = runTest {
        val savedState = SavedStateHandle()
        val viewModel = viewModel(savedState)
        viewModel.type("secret query")
        assertFalse(savedState.keys().any { savedState.get<Any>(it) == "secret query" })
    }

    @Test
    fun `Enter launches the best match app in its own profile and records it`() = runTest {
        val viewModel = viewModel()
        viewModel.type("mai")
        val hit = appResult(workMail)
        answer("mai", SearchSource.Apps, hit, best = hit)

        viewModel.enter()

        assertEquals(listOf(workMail.id), launcher.started)
        assertEquals(WORK_SERIAL, launcher.started.single().profileSerial)
        assertEquals(listOf(workMail.id), index.launched)
        assertEquals(listOf(workMail.usageKey()!!), usage.opened)
        assertFalse(viewModel.state.closeRequested)
        assertTrue(viewModel.leaveAfterOpening())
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
        assertFalse(viewModel.state.closeRequested)
        assertTrue(viewModel.leaveAfterOpening())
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
    fun `Contacts limits both the highlighted row and Enter until All is selected`() = runTest {
        val viewModel = viewModel()
        val app = appResult(maps)
        val contact = contactResult("Maps", key = "maps")
        val matches = mapOf(SearchSource.Apps to listOf(app), SearchSource.Contacts to listOf(contact))
        viewModel.type("maps")
        engine.run("maps").emit(response("maps", matches, bestMatch = app))

        viewModel.onEvent(SearchEvent.FilterSelected(SearchSource.Contacts))
        val block = (viewModel.state.body as SearchBody.Results).blocks.single() as SearchBlock.Rows
        val row = block.rows.single() as SearchRow.Contact
        assertEquals(row.key, viewModel.state.bestMatchKey)
        assertEquals(matches.keys.toList(), viewModel.state.filters)
        assertNull(viewModel.state.store)
        viewModel.enter()
        assertEquals(listOf(row.lookupUri), contactOpener.opened)
        assertTrue(launcher.started.isEmpty())

        viewModel.onEvent(SearchEvent.FilterSelected(null))
        assertEquals(2, (viewModel.state.body as SearchBody.Results).blocks.size)
        assertEquals(viewModel.rowsOf(SearchSource.Apps).single().key, viewModel.state.bestMatchKey)
        viewModel.enter()
        assertEquals(listOf(maps.id), launcher.started)
    }

    @Test
    fun `a contact filter waits for its own answer and blocks app auto-launch`() = runTest {
        preferences.autoLaunch.value = true
        val viewModel = viewModel()
        val contact = contactResult("Marta")
        viewModel.type("ma")
        answer("ma", SearchSource.Contacts, contact, best = contact)
        viewModel.onEvent(SearchEvent.FilterSelected(SearchSource.Contacts))
        viewModel.type("map")
        val app = appResult(maps)
        val leading = response("map", mapOf(SearchSource.Apps to listOf(app)), bestMatch = app)
        engine.run("map").emit(leading.copy(isComplete = false))
        viewModel.enter()
        assertTrue((viewModel.state.body as SearchBody.Results).blocks.isEmpty())
        assertNull(viewModel.state.bestMatchKey)
        assertTrue(launcher.started.isEmpty())

        val late = contactResult("Maps", key = "maps")
        val matches = mapOf(SearchSource.Apps to listOf(app), SearchSource.Contacts to listOf(late))
        engine.run("map").emit(response("map", matches, bestMatch = app))
        assertEquals(listOf(late.id), contactOpener.opened)
        assertTrue(launcher.started.isEmpty())
    }

    @Test
    fun `an empty filtered source keeps All available without opening a different source`() = runTest {
        val viewModel = viewModel()
        val contact = contactResult("Marta")
        viewModel.type("ma")
        answer("ma", SearchSource.Contacts, contact, best = contact)
        viewModel.onEvent(SearchEvent.FilterSelected(SearchSource.Contacts))
        viewModel.type("maps")
        val app = appResult(maps)
        answer("maps", SearchSource.Apps, app, best = app)

        assertEquals(SearchBody.NoResults, viewModel.state.body)
        assertEquals(SearchSource.Contacts, viewModel.state.selectedFilter)
        assertTrue(SearchSource.Contacts in viewModel.state.filters)
        assertNull(viewModel.state.bestMatchKey)
        viewModel.enter()
        assertTrue(launcher.started.isEmpty())
        assertTrue(chips.run.isEmpty())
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
    fun `a contact row opens the contact, records the opening and leaves search once home stops`() = runTest {
        val viewModel = viewModel()
        viewModel.type("petr")
        val hit = contactResult("Petr Novák", "777 123 456")
        answer("petr", SearchSource.Contacts, hit, best = hit)

        val row = viewModel.rowsOf(SearchSource.Contacts).single() as SearchRow.Contact
        assertEquals("777 123 456", row.number)
        viewModel.onEvent(SearchEvent.ContactClicked(row))

        assertEquals(listOf("content://com.android.contacts/contacts/lookup/petr/1"), contactOpener.opened)
        assertEquals(listOf(UsageKey(UsageKind.Contact, "petr")), usage.opened)
        assertFalse(viewModel.state.closeRequested)
        assertTrue(viewModel.leaveAfterOpening())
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
        assertFalse(viewModel.state.closeRequested)
        assertTrue(viewModel.leaveAfterOpening())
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
        assertFalse(viewModel.state.closeRequested)
        assertTrue(viewModel.leaveAfterOpening())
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
        assertFalse(viewModel.state.closeRequested)
        assertTrue(viewModel.leaveAfterOpening())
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
}
