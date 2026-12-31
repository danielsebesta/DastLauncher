package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.apps.usageKey
import dev.sebesta.dastlauncher.feature.search.fakes.app
import dev.sebesta.dastlauncher.feature.search.fakes.appResult
import dev.sebesta.dastlauncher.feature.search.fakes.indexOf
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchRecentlyInstalledTest : SearchViewModelFixture() {
    private val chat = app("Chat").copy(firstInstallTimeMillis = System.currentTimeMillis() - HOUR)

    private fun SearchViewModel.idle(): SearchBody.Idle = state.body as SearchBody.Idle

    private fun List<SearchRow.App>.labels() = map { it.label }

    @Test
    fun `empty search lists a freshly installed app`() = runTest {
        index.index.value = indexOf(maps, chat)
        val viewModel = viewModel()
        viewModel.onEvent(SearchEvent.Opened(""))

        assertEquals(listOf("Chat"), viewModel.idle().recentlyInstalled.labels())
    }

    @Test
    fun `an app installed while search is open appears and an uninstalled one disappears`() = runTest {
        val viewModel = viewModel()
        viewModel.onEvent(SearchEvent.Opened(""))
        assertTrue(viewModel.idle().recentlyInstalled.isEmpty())

        index.index.value = indexOf(maps, chat)
        assertEquals(listOf("Chat"), viewModel.idle().recentlyInstalled.labels())

        index.index.value = indexOf(maps)
        assertTrue(viewModel.idle().recentlyInstalled.isEmpty())
    }

    @Test
    fun `typing replaces the section with results`() = runTest {
        index.index.value = indexOf(maps, chat)
        val viewModel = viewModel()
        viewModel.onEvent(SearchEvent.Opened(""))

        viewModel.type("ch")
        answer("ch", SearchSource.Apps, appResult(chat))

        assertFalse(viewModel.state.body is SearchBody.Idle)
    }

    @Test
    fun `a recently installed app is not repeated among the suggestions`() = runTest {
        index.index.value = indexOf(maps, chat)
        usage.recordOpen(chat.usageKey()!!)
        usage.recordOpen(maps.usageKey()!!)
        val viewModel = viewModel()
        viewModel.onEvent(SearchEvent.Opened(""))

        assertEquals(listOf("Chat"), viewModel.idle().recentlyInstalled.labels())
        assertEquals(listOf("Maps"), viewModel.idle().suggestions.labels())
    }

    @Test
    fun `recent apps do not take the places of suggestions`() = runTest {
        val used = (1..SUGGESTED_MAX).map { app("App$it") }
        index.index.value = indexOf(chat, *used.toTypedArray())
        usage.recordOpen(chat.usageKey()!!)
        used.forEach { usage.recordOpen(it.usageKey()!!) }
        val viewModel = viewModel()
        viewModel.onEvent(SearchEvent.Opened(""))

        assertEquals(listOf("Chat"), viewModel.idle().recentlyInstalled.labels())
        assertEquals(SUGGESTED_MAX, viewModel.idle().suggestions.size)
        assertFalse("Chat" in viewModel.idle().suggestions.labels())
    }

    @Test
    fun `turning suggestions off also hides the section`() = runTest {
        index.index.value = indexOf(maps, chat)
        options.emptyFieldSuggestions.value = false
        val viewModel = viewModel()
        viewModel.onEvent(SearchEvent.Opened(""))

        assertTrue(viewModel.idle().recentlyInstalled.isEmpty())
    }

    private companion object {
        const val HOUR = 3_600_000L
    }
}
