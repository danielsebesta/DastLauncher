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

class SearchViewModelSessionTest : SearchViewModelFixture() {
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
        answer("maps", SearchSource.Apps)
        assertEquals(StoreApp("Play Store"), viewModel.state.store)
    }

    @Test
    fun `the store row is hidden when no store resolves and returns when one appears`() = runTest {
        store.store = null
        val viewModel = viewModel()
        viewModel.type("maps")
        answer("maps", SearchSource.Apps)
        assertNull(viewModel.state.store)
        store.store = StoreApp(null)
        viewModel.onEvent(SearchEvent.Resumed)
        assertEquals(StoreApp(null), viewModel.state.store)
    }

    @Test
    fun `tapping the store row opens the store with the text and leaves search once home stops`() = runTest {
        val viewModel = viewModel()
        viewModel.type("maps")
        viewModel.onEvent(SearchEvent.StoreSearchClicked("maps"))
        assertEquals(listOf("maps"), store.opened)
        assertFalse(viewModel.state.closeRequested)
        assertTrue(viewModel.leaveAfterOpening())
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
    fun `a kept text is searched again when the same search reopens`() = runTest {
        val viewModel = viewModel()
        viewModel.type("ma")
        viewModel.onEvent(SearchEvent.CloseRequested)
        viewModel.onEvent(SearchEvent.CloseHandled)

        viewModel.onEvent(SearchEvent.Opened(""))

        assertEquals("ma", viewModel.state.text)
        assertEquals(listOf("ma", "ma"), engine.started.filter { it == "ma" })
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
        assertFalse(viewModel.state.closeRequested)
        assertTrue(viewModel.leaveAfterOpening())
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
        assertFalse(viewModel.state.closeRequested)
        assertTrue(viewModel.leaveAfterOpening())
    }
}
