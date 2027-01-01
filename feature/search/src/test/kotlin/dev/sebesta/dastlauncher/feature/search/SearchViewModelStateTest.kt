package dev.sebesta.dastlauncher.feature.search

import androidx.lifecycle.SavedStateHandle
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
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
import dev.sebesta.dastlauncher.feature.search.model.FieldTextRequest
import dev.sebesta.dastlauncher.feature.search.model.SearchBanner
import dev.sebesta.dastlauncher.feature.search.model.SearchMessage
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
class SearchViewModelStateTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val engine = FakeSearchEngine()
    private val index = FakeAppIndexRepository()
    private val usage = RecordingUsageStore(InMemoryUsageStore(clock = { 0L }))
    private val launcher = FakeAppLauncher()
    private val appSettingsOpener = FakeAppSettingsOpener()
    private val systemSettingsOpener = FakeSystemSettingsOpener()
    private val banners = FakeBannerSource()
    private val store = FakeStoreSearch()
    private var now = 0L
    private val memory = SearchTextMemory { now }

    private fun TestScope.viewModel(savedState: SavedStateHandle = SavedStateHandle()): SearchViewModel {
        val privateSpaceOpener = PrivateSpaceSearchOpener(index, FakePrivateSpaceSettingsOpener(), backgroundScope)
        val opener = SearchOpener(
            index,
            launcher,
            FakeContactOpener(),
            FakeShortcutLauncher(),
            FakeResultCopier(),
            FakeChipRunner(),
            store,
            FakeLauncherSettingsOpener(),
            privateSpaceOpener,
            systemSettingsOpener,
        )
        val menu = SearchMenuHost(
            FakeSearchPreferences(),
            FakeSearchOptionPreferences(),
            FakeMenuEngines(),
            FakeWebPrivacy(),
            FakeSwipeUpSearch(),
        )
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
            savedState,
            FakeContactPhotoLoader,
            FakeActiveFocusMode(),
            { flowOf(AppActivity()) },
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return viewModel
    }

    private val SearchViewModel.state get() = uiState.value

    private fun SearchViewModel.type(text: String) = onEvent(SearchEvent.TextChanged(text))

    @Test
    fun `the text search opened with does not replace what was typed`() = runTest {
        val viewModel = viewModel()
        viewModel.onEvent(SearchEvent.Opened("k"))
        viewModel.type("maps")

        viewModel.onEvent(SearchEvent.Opened("k"))

        assertEquals("maps", viewModel.state.text)
    }

    @Test
    fun `a new view model opens empty because the typed text is never saved`() = runTest {
        val savedState = SavedStateHandle()
        val viewModel = viewModel(savedState)
        viewModel.type("maps")

        val recreated = viewModel(savedState)
        recreated.onEvent(SearchEvent.Opened(""))

        assertEquals("", recreated.state.text)
        assertEquals(true, savedState.get<Boolean>("searchTextEdited"))
    }

    @Test
    fun `closing search lets rule 5 take over from the saved text`() = runTest {
        val savedState = SavedStateHandle()
        val viewModel = viewModel(savedState)
        viewModel.type("maps")
        viewModel.onEvent(SearchEvent.CloseRequested)

        val reopened = viewModel(savedState)
        reopened.onEvent(SearchEvent.Opened(""))

        assertEquals("maps", reopened.state.text)
    }

    @Test
    fun `a permanently denied permission opens the app settings page instead of asking`() = runTest {
        val viewModel = viewModel()
        viewModel.onEvent(SearchEvent.PermissionBlocked)

        viewModel.onEvent(SearchEvent.BannerConfirmed(SearchBanner.Contacts))

        assertTrue(viewModel.state.permissionBlocked)
        assertNull(viewModel.state.permissionToAsk)
        assertEquals(1, appSettingsOpener.opened)
    }

    @Test
    fun `a granted permission asks the screen as before`() = runTest {
        val viewModel = viewModel()

        viewModel.onEvent(SearchEvent.BannerConfirmed(SearchBanner.Contacts))

        assertEquals(SearchBanner.Contacts.permission, viewModel.state.permissionToAsk)
        assertEquals(0, appSettingsOpener.opened)
    }

    @Test
    fun `a device settings row opens its page and leaves search once home stops`() = runTest {
        val row = SearchRow.SystemSetting("system-setting:wifi", "Wi-Fi", "Settings", null)
        val viewModel = viewModel()

        viewModel.onEvent(SearchEvent.SystemSettingClicked(row))

        assertEquals(listOf("system-setting:wifi"), systemSettingsOpener.opened)
        assertFalse(viewModel.state.closeRequested)
        assertTrue(viewModel.leaveAfterOpening())
    }

    @Test
    fun `a page that no longer answers keeps search open and says so`() = runTest {
        systemSettingsOpener.succeeds = false
        val row = SearchRow.SystemSetting("system-setting:nfc", "NFC", "Settings", null)
        val viewModel = viewModel()

        viewModel.onEvent(SearchEvent.SystemSettingClicked(row))

        assertEquals(SearchMessage.NothingCanOpen, viewModel.state.message)
        assertTrue(!viewModel.state.closeRequested)
    }

    @Test
    fun `the same view model, reopened thirty seconds after closing, opens empty and clears the field`() = runTest {
        val viewModel = viewModel()
        viewModel.onEvent(SearchEvent.Opened(""))
        viewModel.type("chr")
        viewModel.close()
        now += THIRTY_SECONDS

        viewModel.onEvent(SearchEvent.Opened(""))

        assertEquals("", viewModel.state.text)
        assertEquals(FieldTextRequest(""), viewModel.state.fieldText)
    }

    @Test
    fun `the same view model, reopened within thirty seconds, brings the text back selected`() = runTest {
        val viewModel = viewModel()
        viewModel.onEvent(SearchEvent.Opened(""))
        viewModel.type("chr")
        viewModel.close()
        now += THIRTY_SECONDS - 1

        viewModel.onEvent(SearchEvent.Opened(""))

        assertEquals("chr", viewModel.state.text)
        assertEquals(FieldTextRequest("chr", selectAll = true), viewModel.state.fieldText)
    }

    @Test
    fun `after a result opened, the same view model does not put the restored text back into the field`() = runTest {
        val viewModel = viewModel()
        viewModel.onEvent(SearchEvent.Opened(""))
        viewModel.type("wifi")
        viewModel.close()
        viewModel.onEvent(SearchEvent.Opened(""))
        viewModel.onEvent(SearchEvent.SystemSettingClicked(WIFI))
        viewModel.leaveAfterOpening()

        viewModel.onEvent(SearchEvent.Opened(""))

        assertEquals("", viewModel.state.text)
        assertNull(viewModel.state.fieldText)
    }

    @Test
    fun `opening a result keeps search on screen and its text until home stops`() = runTest {
        val viewModel = viewModel()
        viewModel.onEvent(SearchEvent.Opened(""))
        viewModel.type("wifi")
        viewModel.onEvent(SearchEvent.SystemSettingClicked(WIFI))

        assertFalse(viewModel.state.closeRequested)
        assertEquals("wifi", viewModel.state.text)

        assertTrue(viewModel.leaveAfterOpening())
        assertEquals("", viewModel.state.text)
        assertFalse(viewModel.leaveAfterOpening())
    }

    @Test
    fun `a stop without an opened result leaves search alone`() = runTest {
        val viewModel = viewModel()
        viewModel.onEvent(SearchEvent.Opened(""))
        viewModel.type("wifi")

        assertFalse(viewModel.leaveAfterOpening())
        assertEquals("wifi", viewModel.state.text)
    }

    @Test
    fun `search left by the Home button keeps the text for thirty seconds only`() = runTest {
        val viewModel = viewModel()
        viewModel.onEvent(SearchEvent.Opened(""))
        viewModel.type("chr")
        viewModel.onEvent(SearchEvent.Left)
        assertFalse(viewModel.state.closeRequested)

        now += THIRTY_SECONDS - 1
        viewModel.onEvent(SearchEvent.Opened(""))
        assertEquals(FieldTextRequest("chr", selectAll = true), viewModel.state.fieldText)

        viewModel.onEvent(SearchEvent.Left)
        now += THIRTY_SECONDS
        viewModel.onEvent(SearchEvent.Opened(""))
        assertEquals("", viewModel.state.text)
    }

    private fun SearchViewModel.close() {
        onEvent(SearchEvent.CloseRequested)
        onEvent(SearchEvent.CloseHandled)
    }

    private companion object {
        const val THIRTY_SECONDS = 30_000_000_000L
        val WIFI = SearchRow.SystemSetting("system-setting:wifi", "Wi-Fi", "Settings", null)
    }
}
