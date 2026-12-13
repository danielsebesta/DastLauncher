package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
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
        // The lettered all-apps list below still holds every app, suggestions included.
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
        // Untick both suggestions, then tick Maps and Phone in that order.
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

        // Messages starts ticked as a suggestion; untick it so only the work app is written.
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
    fun backLeavesWithoutWriting() = runTest {
        val viewModel = picker()

        viewModel.onEvent(FavouritePickerEvent.CancelRequested)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isCancelled)
        assertEquals(emptyList<FavouriteItem>(), library.items.value)
    }

    @Test
    fun aSuspendedAppIsNotOffered() = runTest {
        index.current.value = readyIndex(entry("com.example.maps", "Maps", isSuspended = true))

        assertEquals(emptyList<String>(), picker().uiState.value.rows.map { it.label })
    }

    /** The view model with one subscriber, so its `WhileSubscribed` state is live, as it is on screen. */
    private fun TestScope.picker(): FavouritePickerViewModel {
        val viewModel = FavouritePickerViewModel(index, library, FakeDefaultAppPackages())
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()
        return viewModel
    }

    private fun app(packageName: String, profile: StoredProfileKind = StoredProfileKind.Personal) =
        FavouriteItem.App(AppKey(packageName, "$packageName.Main", profile))

    private companion object {
        const val WORK_SERIAL = 10L
    }
}
