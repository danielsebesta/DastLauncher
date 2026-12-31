package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.launchHistoryKey
import dev.sebesta.dastlauncher.data.search.apps.usageKey
import dev.sebesta.dastlauncher.feature.search.fakes.app
import dev.sebesta.dastlauncher.feature.search.fakes.indexOf
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchRecentlyOpenedTest : SearchViewModelFixture() {
    private val chat = app("Chat")
    private val notes = app("Notes")

    private fun SearchViewModel.idle(): SearchBody.Idle = state.body as SearchBody.Idle

    private fun List<SearchRow.App>.labels() = map { it.label }

    private fun opened(vararg apps: AppEntry) = AppActivity(
        openedMillis = apps.withIndex().associate { (position, app) ->
            launchHistoryKey(app.id, app.profileKind)!! to (apps.size - position).toLong()
        },
    )

    @Test
    fun `the app opened last comes first and the row has a limit`() = runTest {
        val apps = (1..RECENTLY_OPENED_MAX + 2).map { app("App$it") }.toTypedArray()
        index.index.value = indexOf(*apps)
        activity.value = opened(*apps)

        val shown = viewModel().idle().recentlyOpened.labels()

        assertEquals((1..RECENTLY_OPENED_MAX).map { "App$it" }, shown)
    }

    @Test
    fun `an app shown in the row is not suggested again`() = runTest {
        index.index.value = indexOf(maps, chat)
        activity.value = opened(chat)
        usage.recordOpen(maps.usageKey()!!)
        usage.recordOpen(chat.usageKey()!!)

        val idle = viewModel().idle()

        assertEquals(listOf("Chat"), idle.recentlyOpened.labels())
        assertEquals(listOf("Maps"), idle.suggestions.labels())
    }

    @Test
    fun `a favourite is not suggested because it is already on Home`() = runTest {
        index.index.value = indexOf(maps, chat)
        activity.value = AppActivity(favourites = setOf(launchHistoryKey(chat.id, chat.profileKind)!!))
        usage.recordOpen(maps.usageKey()!!)
        usage.recordOpen(chat.usageKey()!!)

        assertEquals(listOf("Maps"), viewModel().idle().suggestions.labels())
    }

    @Test
    fun `hidden, suspended and private apps stay out of the row`() = runTest {
        val hidden = app("Secret").copy(hiddenLevel = HiddenLevel.SearchOnly)
        val suspended = app("Game").copy(isSuspended = true)
        index.index.value = indexOf(maps, hidden, suspended, app("Vault", ProfileKind.Private))
        activity.value = opened(hidden, suspended, maps)

        assertEquals(listOf("Maps"), viewModel().idle().recentlyOpened.labels())
    }

    @Test
    fun `the row keeps its order while search is open`() = runTest {
        index.index.value = indexOf(chat, notes)
        activity.value = opened(chat, notes)
        val viewModel = viewModel()
        viewModel.onEvent(SearchEvent.Opened(""))

        activity.value = opened(notes, chat)
        assertEquals(listOf("Chat", "Notes"), viewModel.idle().recentlyOpened.labels())

        viewModel.onEvent(SearchEvent.CloseRequested)
        viewModel.onEvent(SearchEvent.Opened(""))
        assertEquals(listOf("Notes", "Chat"), viewModel.idle().recentlyOpened.labels())
    }

    @Test
    fun `turning suggestions off also hides the row`() = runTest {
        index.index.value = indexOf(maps)
        activity.value = opened(maps)
        options.emptyFieldSuggestions.value = false

        assertTrue(viewModel().idle().isEmpty)
    }

    @Test
    fun `nothing is suggested before the favorites are known`() = runTest {
        usage.recordOpen(maps.usageKey()!!)
        val apps = EmptySearchApps(usage)

        assertTrue(apps.from(indexOf(maps), mode = null, activity = null).isEmpty)
        assertEquals(listOf("Maps"), apps.from(indexOf(maps), mode = null, AppActivity()).suggestions.labels())
    }
}
