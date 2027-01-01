package dev.sebesta.dastlauncher.feature.search

import androidx.lifecycle.SavedStateHandle
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.apps.PrivateSpaceSearchEntry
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
import dev.sebesta.dastlauncher.feature.search.fakes.appResult
import dev.sebesta.dastlauncher.feature.search.fakes.indexOf
import dev.sebesta.dastlauncher.feature.search.fakes.privateSpaceResult
import dev.sebesta.dastlauncher.feature.search.fakes.response
import dev.sebesta.dastlauncher.feature.search.model.SearchBlock
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelPrivateSpaceTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val maps = app("Maps")
    private val engine = FakeSearchEngine()
    private val index = FakeAppIndexRepository(indexOf(maps))
    private val usage = RecordingUsageStore(InMemoryUsageStore(clock = { 0L }))
    private val launcher = FakeAppLauncher()
    private val privateSpaceSettings = FakePrivateSpaceSettingsOpener()
    private val preferences = FakeSearchPreferences()
    private var now = 0L
    private val memory = SearchTextMemory { now }
    private val appSettingsOpener = FakeAppSettingsOpener()

    private fun TestScope.viewModel(): SearchViewModel {
        val privateSpaceOpener = PrivateSpaceSearchOpener(
            index,
            privateSpaceSettings,
            CoroutineScope(UnconfinedTestDispatcher(testScheduler)),
        )
        val opener = SearchOpener(
            index,
            launcher,
            FakeContactOpener(),
            FakeShortcutLauncher(),
            FakeResultCopier(),
            FakeChipRunner(),
            FakeStoreSearch(),
            FakeLauncherSettingsOpener(),
            privateSpaceOpener,
            FakeSystemSettingsOpener(),
        )
        val menu = SearchMenuHost(
            preferences,
            FakeSearchOptionPreferences(),
            FakeMenuEngines(),
            FakeWebPrivacy(),
            FakeSwipeUpSearch(),
        )
        val banners = FakeBannerSource()
        val store = FakeStoreSearch()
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

    private fun lockedSpace() = PrivateSpace(
        serial = 42,
        isLocked = true,
        isHiddenWhenLocked = null,
        entries = emptyList(),
    )

    @Test
    fun `the private space row shows for the synthetic result and marks the best match`() = runTest {
        index.index.value = indexOf(maps).copy(privateSpace = lockedSpace())
        val viewModel = viewModel()
        viewModel.type("private space")
        val hit = privateSpaceResult()
        answer("private space", SearchSource.Apps, hit, best = hit)

        val row = viewModel.rowsOf(SearchSource.Apps).single() as SearchRow.PrivateSpace
        assertEquals(PrivateSpaceSearchEntry.ID_UNLOCK, row.id)
        assertEquals("Private space", row.label)
        assertEquals(row.key, viewModel.state.bestMatchKey)
    }

    @Test
    fun `tapping the private space row unlocks the locked space and records nothing`() = runTest {
        index.index.value = indexOf(maps).copy(privateSpace = lockedSpace())
        val viewModel = viewModel()
        viewModel.type("private space")
        val hit = privateSpaceResult()
        answer("private space", SearchSource.Apps, hit, best = hit)

        val row = viewModel.rowsOf(SearchSource.Apps).single() as SearchRow.PrivateSpace
        viewModel.onEvent(SearchEvent.PrivateSpaceClicked(row))

        assertEquals(listOf(42L to false), index.profilePauses)
        assertEquals(0, privateSpaceSettings.opened)
        assertTrue(launcher.started.isEmpty() && usage.opened.isEmpty())
        assertFalse(viewModel.state.closeRequested)
        assertTrue(viewModel.leaveAfterOpening())
    }

    @Test
    fun `the setup row opens the system settings when no space exists`() = runTest {
        index.index.value = indexOf(maps).copy(isPrivateSpaceEntryAvailable = true)
        val viewModel = viewModel()
        viewModel.type("private space")
        val hit = privateSpaceResult(PrivateSpaceSearchEntry.ID_SETUP)
        answer("private space", SearchSource.Apps, hit, best = hit)

        val row = viewModel.rowsOf(SearchSource.Apps).single() as SearchRow.PrivateSpace
        assertEquals(PrivateSpaceSearchEntry.ID_SETUP, row.id)
        viewModel.onEvent(SearchEvent.PrivateSpaceClicked(row))

        assertEquals(1, privateSpaceSettings.opened)
        assertTrue(index.profilePauses.isEmpty())
        assertFalse(viewModel.state.closeRequested)
        assertTrue(viewModel.leaveAfterOpening())
    }

    @Test
    fun `Enter on the private space row opens it like a tap`() = runTest {
        index.index.value = indexOf(maps).copy(privateSpace = lockedSpace())
        val viewModel = viewModel()
        viewModel.type("private space")
        val hit = privateSpaceResult()
        answer("private space", SearchSource.Apps, hit, best = hit)

        viewModel.enter()

        assertEquals(listOf(42L to false), index.profilePauses)
        assertFalse(viewModel.state.closeRequested)
        assertTrue(viewModel.leaveAfterOpening())
    }

    @Test
    fun `an unlocked space shows no synthetic row even for a stale answer`() = runTest {
        index.index.value = indexOf(maps).copy(
            privateSpace = PrivateSpace(
                serial = 42,
                isLocked = false,
                isHiddenWhenLocked = null,
                entries = emptyList(),
            ),
        )
        val viewModel = viewModel()
        viewModel.type("private space")
        val hit = privateSpaceResult()
        answer("private space", SearchSource.Apps, hit, best = hit)

        val rows = (viewModel.state.body as? SearchBody.Results)?.blocks.orEmpty()
            .filterIsInstance<SearchBlock.Rows>().flatMap { it.rows }
        assertTrue(rows.none { it is SearchRow.PrivateSpace })
    }

    @Test
    fun `locking the space removes its app rows at once`() = runTest {
        val vault = app("Vault", ProfileKind.Private)
        index.index.value = indexOf(maps).copy(
            privateSpace = PrivateSpace(
                serial = 20,
                isLocked = false,
                isHiddenWhenLocked = null,
                entries = listOf(vault),
            ),
        )
        val viewModel = viewModel()
        viewModel.type("va")
        val hit = appResult(vault)
        answer("va", SearchSource.Apps, hit, best = hit)

        val shown = viewModel.rowsOf(SearchSource.Apps).single() as SearchRow.App
        assertEquals("Vault", shown.label)
        assertEquals(ProfileKind.Private, shown.profile)

        index.index.value = index.index.value.copy(
            privateSpace = PrivateSpace(
                serial = 20,
                isLocked = true,
                isHiddenWhenLocked = null,
                entries = listOf(vault),
            ),
        )

        val rows = (viewModel.state.body as? SearchBody.Results)?.blocks.orEmpty()
            .filterIsInstance<SearchBlock.Rows>().flatMap { it.rows }
        assertTrue(rows.none { (it as? SearchRow.App)?.label == "Vault" })
    }

    @Test
    fun `auto-launch never opens the private space row`() = runTest {
        preferences.autoLaunch.value = true
        index.index.value = indexOf(maps).copy(privateSpace = lockedSpace())
        val viewModel = viewModel()
        viewModel.type("private")
        viewModel.type("private space")
        val hit = privateSpaceResult()
        answer("private space", SearchSource.Apps, hit, best = hit)

        assertTrue(index.profilePauses.isEmpty())
        assertEquals(0, privateSpaceSettings.opened)
        assertTrue(launcher.started.isEmpty())
        assertFalse(viewModel.state.closeRequested)
    }
}
