package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import dev.sebesta.dastlauncher.feature.search.fakes.FakeMenuEngines
import dev.sebesta.dastlauncher.feature.search.fakes.FakeSearchOptionPreferences
import dev.sebesta.dastlauncher.feature.search.fakes.FakeSearchPreferences
import dev.sebesta.dastlauncher.feature.search.fakes.FakeSwipeUpSearch
import dev.sebesta.dastlauncher.feature.search.fakes.FakeWebPrivacy
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The field menu writes each option to the store that already owns it. */
@OptIn(ExperimentalCoroutinesApi::class)
class SearchMenuHostTest {
    @Test
    fun `each option writes its existing setting and the state follows`() = runTest(UnconfinedTestDispatcher()) {
        val options = FakeSearchOptionPreferences()
        val engines = FakeMenuEngines()
        val privacy = FakeWebPrivacy(emptySet())
        val swipeUp = FakeSwipeUpSearch()
        val host = SearchMenuHost(FakeSearchPreferences(), options, engines, privacy, swipeUp)
        val state = host.state(backgroundScope)

        host.apply(SearchEvent.MenuChange.Contacts(false))
        host.apply(SearchEvent.MenuChange.Calculator(false))
        host.apply(SearchEvent.MenuChange.Suggestions(false))
        host.apply(SearchEvent.MenuChange.SwipeUp(false))
        host.apply(SearchEvent.MenuChange.Engine("ecosia"))
        host.acknowledge("google")
        host.acknowledge(WebEngine.None.id)

        assertFalse(options.contacts.value)
        assertFalse(options.calculator.value)
        assertFalse(options.emptyFieldSuggestions.value)
        assertFalse(swipeUp.opens.value)
        assertEquals("ecosia", engines.chosen.value.id)
        assertEquals(setOf("google"), privacy.acknowledged.value)
        assertFalse(state.value.contacts)
        assertFalse(state.value.calculator)
        assertFalse(state.value.suggestions)
        assertFalse(state.value.swipeUpToSearch)
        assertEquals("ecosia", state.value.engineId)
        assertEquals(setOf("google"), state.value.acknowledgedEngineIds)
    }

    @Test
    fun `an unknown engine id is not stored`() = runTest(UnconfinedTestDispatcher()) {
        val engines = FakeMenuEngines()
        val privacy = FakeWebPrivacy(emptySet())
        val host = SearchMenuHost(
            FakeSearchPreferences(),
            FakeSearchOptionPreferences(),
            engines,
            privacy,
            FakeSwipeUpSearch(),
        )

        host.apply(SearchEvent.MenuChange.Engine("nope"))
        host.acknowledge("nope")

        assertEquals(WebEngine.Default.id, engines.chosen.value.id)
        assertTrue(privacy.acknowledged.value.isEmpty())
    }
}
