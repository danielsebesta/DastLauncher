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

/** The fakes, the ViewModel factory and the reading helpers the search ViewModel tests share. */
@OptIn(ExperimentalCoroutinesApi::class)
abstract class SearchViewModelFixture {
    internal companion object {
        const val NANOS_PER_MILLI = 1_000_000L
    }

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    internal val maps = app("Maps")
    internal val workMail = app("Mail", ProfileKind.Work)
    internal val engine = FakeSearchEngine()
    internal val index = FakeAppIndexRepository(indexOf(maps, workMail))

    // Frozen clock: wall-clock decay could push a fixture score just below its usage-level bound mid-test.
    internal val usage = RecordingUsageStore(InMemoryUsageStore(clock = { 0L }))
    internal val launcher = FakeAppLauncher()
    internal val contactOpener = FakeContactOpener()
    internal val shortcutLauncher = FakeShortcutLauncher()
    internal val launcherSettingsOpener = FakeLauncherSettingsOpener()
    internal val appSettingsOpener = FakeAppSettingsOpener()
    internal val copier = FakeResultCopier()
    internal val chips = FakeChipRunner()
    internal val banners = FakeBannerSource()
    internal val store = FakeStoreSearch()
    internal val preferences = FakeSearchPreferences()
    internal val options = FakeSearchOptionPreferences()
    internal val engines = FakeMenuEngines()
    internal val privacy = FakeWebPrivacy()
    internal val swipeUp = FakeSwipeUpSearch()
    internal var now = 0L
    internal val memory = SearchTextMemory { now }

    internal fun TestScope.viewModel(savedState: SavedStateHandle = SavedStateHandle()): SearchViewModel {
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
            savedState,
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return viewModel
    }

    internal val SearchViewModel.state get() = uiState.value

    internal fun SearchViewModel.type(text: String) = onEvent(SearchEvent.TextChanged(text))

    internal fun SearchViewModel.enter() = onEvent(SearchEvent.EnterPressed)

    internal fun SearchViewModel.appRows(): List<SearchRow> =
        (state.body as SearchBody.Results).blocks.filterIsInstance<SearchBlock.Rows>().single().rows

    internal fun SearchViewModel.rowsOf(source: SearchSource): List<SearchRow> =
        (state.body as SearchBody.Results).blocks.filterIsInstance<SearchBlock.Rows>()
            .first { it.source == source }
            .rows

    internal suspend fun answer(
        text: String,
        source: SearchSource,
        vararg results: SearchResult,
        best: SearchResult? = null,
    ) = engine.run(text).emit(response(text, mapOf(source to results.toList()), bestMatch = best))
}
