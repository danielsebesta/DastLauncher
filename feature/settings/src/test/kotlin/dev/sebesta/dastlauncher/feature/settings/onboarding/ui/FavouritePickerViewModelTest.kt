package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.lifecycle.SavedStateHandle
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.usage.ScreenTime
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

@OptIn(ExperimentalCoroutinesApi::class)
class FavouritePickerViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val phone = entry("com.android.dialer", "Phone")
    private val messages = entry("com.google.android.apps.messaging", "Messages")
    private val maps = entry("com.example.maps", "Maps")
    private val index = FakeAppIndexRepository(readyIndex(phone, messages, maps))
    private val library = FakeLibraryStore()

    @Test
    fun startsWithTheEssentialsTicked() = runTest {
        val viewModel = picker()

        val selected = viewModel.uiState.value.rows.filter { it.isSelected }

        assertEquals(listOf("Phone", "Messages"), selected.map { it.label })
        assertEquals(2, viewModel.uiState.value.selectedCount)
    }

    @Test
    fun theSuggestionsLeadThePickerTicked() = runTest {
        val state = picker().uiState.value

        assertEquals(listOf("Phone", "Messages"), state.suggestions.map { it.label })
        assertTrue(state.suggestions.all { it.isSelected })
        assertEquals(listOf("Maps", "Messages", "Phone"), state.rows.map { it.label }.sorted())
    }

    @Test
    fun untickingASuggestionLeavesItInPlace() = runTest {
        val viewModel = picker()

        viewModel.onEvent(FavouritePickerEvent.Toggled(phone.id))
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(listOf("Phone", "Messages"), state.suggestions.map { it.label })
        assertFalse(state.suggestions.first().isSelected)
        assertEquals(1, state.selectedCount)
    }

    @Test
    fun searchingHidesTheSuggestionsSection() = runTest {
        val viewModel = picker()

        viewModel.onEvent(FavouritePickerEvent.QueryChanged("map"))
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(emptyList<FavouritePickerRow>(), state.suggestions)
        assertEquals(listOf("Maps"), state.rows.map { it.label })
    }

    @Test
    fun doesNotPreselectAnAppThePhoneDoesNotHave() = runTest {
        index.current.value = readyIndex(maps)

        val state = picker().uiState.value

        assertEquals(0, state.selectedCount)
        assertFalse(state.rows.single().isSelected)
    }

    @Test
    fun aTickDoesNotMoveTheRows() = runTest {
        val viewModel = picker()
        val before = viewModel.uiState.value.rows.map { it.label }

        viewModel.onEvent(FavouritePickerEvent.Toggled(maps.id))
        advanceUntilIdle()

        val after = viewModel.uiState.value
        assertEquals(before, after.rows.map { it.label })
        assertEquals(3, after.selectedCount)
    }

    @Test
    fun theSearchFieldNarrowsTheList() = runTest {
        val viewModel = picker()

        viewModel.onEvent(FavouritePickerEvent.QueryChanged("map"))
        advanceUntilIdle()

        assertEquals(listOf("Maps"), viewModel.uiState.value.rows.map { it.label })
    }

    @Test
    fun doneWritesTheTickedAppsInTheOrderTheyWereTicked() = runTest {
        val viewModel = picker()
        viewModel.onEvent(FavouritePickerEvent.Toggled(phone.id))
        viewModel.onEvent(FavouritePickerEvent.Toggled(messages.id))
        viewModel.onEvent(FavouritePickerEvent.Toggled(maps.id))
        viewModel.onEvent(FavouritePickerEvent.Toggled(phone.id))

        viewModel.onEvent(FavouritePickerEvent.Confirmed)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isDone)
        assertEquals(
            listOf(app("com.example.maps"), app("com.android.dialer")),
            library.items.value,
        )
    }

    @Test
    fun anEmptyPickerSavesNothingAndStillFinishes() = runTest {
        index.current.value = readyIndex(maps)
        val viewModel = picker()

        viewModel.onEvent(FavouritePickerEvent.Confirmed)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isDone)
        assertEquals(emptyList<FavouriteItem>(), library.items.value)
    }

    @Test
    fun aWorkAppIsStoredAsWork() = runTest {
        val teams = entry("com.example.teams", "Teams", serial = WORK_SERIAL, kind = ProfileKind.Work)
        index.current.value = readyIndex(
            messages,
            teams,
            profiles = personalProfile() + AppProfile(serial = WORK_SERIAL, kind = ProfileKind.Work, isPaused = false),
        )
        val viewModel = picker()

        viewModel.onEvent(FavouritePickerEvent.Toggled(messages.id))
        viewModel.onEvent(FavouritePickerEvent.Toggled(teams.id))
        viewModel.onEvent(FavouritePickerEvent.Confirmed)
        advanceUntilIdle()

        assertEquals(
            listOf(app("com.example.teams", profile = StoredProfileKind.Work)),
            library.items.value,
        )
    }

    @Test
    fun theMostUsedAppsFollowTheEssentialsButOtherLaunchersDoNot() = runTest {
        val used = FakeScreenTime(listOf("bitpit.launcher", "com.example.maps", "com.android.dialer"))
        index.current.value = readyIndex(phone, messages, maps, entry("bitpit.launcher", "Niagara"))

        val state = picker(FakeDefaultApps(launchers = setOf("bitpit.launcher")), screenTime = used).uiState.value

        assertEquals(listOf("Phone", "Messages", "Maps"), state.suggestions.map { it.label })
        assertEquals(listOf(true, true, false), state.suggestions.map { it.isSelected })
    }

    @Test
    fun whatIsAlreadyAFavouriteIsNotSuggestedAgain() = runTest {
        library.items.value = listOf(app("com.android.dialer"))

        assertEquals(listOf("Messages"), picker().uiState.value.suggestions.map { it.label })
    }

    @Test
    fun aSuspendedAppIsNotOffered() = runTest {
        index.current.value = readyIndex(entry("com.example.maps", "Maps", isSuspended = true))

        assertEquals(emptyList<String>(), picker().uiState.value.rows.map { it.label })
    }

    @Test
    fun nothingCanBeTickedBeforeTheSuggestionsAreIn() = runTest {
        val viewModel = picker(FakeDefaultApps(answersAfter = { delay(LOOKUP_MILLIS) }), settle = false)
        runCurrent()
        assertTrue(viewModel.uiState.value.isLoading)

        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(2, viewModel.uiState.value.selectedCount)
    }

    @Test
    fun anAppThatIsRemovedDuringTheLookupIsNotSuggested() = runTest {
        val viewModel = picker(FakeDefaultApps(answersAfter = { index.current.value = readyIndex(messages, maps) }))

        assertEquals(listOf("Messages"), viewModel.uiState.value.suggestions.map { it.label })
        assertEquals(1, viewModel.uiState.value.selectedCount)
    }

    @Test
    fun theTicksSurviveTheEndOfTheProcess() = runTest {
        val savedState = SavedStateHandle()
        val first = picker(savedState = savedState)
        first.onEvent(FavouritePickerEvent.Toggled(phone.id))
        first.onEvent(FavouritePickerEvent.Toggled(maps.id))
        advanceUntilIdle()

        val restored = picker(savedState = savedState).uiState.value

        assertEquals(setOf("Messages", "Maps"), restored.rows.filter { it.isSelected }.map { it.label }.toSet())
        assertEquals(listOf("Phone", "Messages"), restored.suggestions.map { it.label })
    }

    private fun TestScope.picker(
        defaults: DefaultApps = FakeDefaultApps(),
        settle: Boolean = true,
        screenTime: ScreenTime = FakeScreenTime(),
        savedState: SavedStateHandle = SavedStateHandle(),
    ): FavouritePickerViewModel {
        val viewModel = FavouritePickerViewModel(index, library, defaults, screenTime, savedState)
        backgroundScope.launch { viewModel.uiState.collect {} }
        if (settle) advanceUntilIdle()
        return viewModel
    }

    private fun app(packageName: String, profile: StoredProfileKind = StoredProfileKind.Personal) =
        FavouriteItem.App(AppKey(packageName, "$packageName.Main", profile))

    private companion object {
        const val WORK_SERIAL = 10L
        const val LOOKUP_MILLIS = 100L
    }
}
