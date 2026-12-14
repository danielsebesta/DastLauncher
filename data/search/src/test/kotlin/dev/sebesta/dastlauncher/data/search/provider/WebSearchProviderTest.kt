package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.WebResult
import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WebSearchProviderTest {
    private val chosen = MutableStateFlow(listOf(WebEngine.Default))
    private val provider = WebSearchProvider(chosen)

    private suspend fun results(text: String) = provider.search(
        SearchQuery(text, TextNormalizer()),
    ).first().filterIsInstance<WebResult>()

    @Test
    fun `the chosen engine builds the address from the text`() = runTest {
        chosen.value = listOf(WebEngine.byId("bing")!!)
        assertEquals(listOf("https://www.bing.com/search?q=k%C4%8Dko%20%2B"), results("kčko +").map { it.url })
    }

    @Test
    fun `the browser default engine has no address so the system web search runs`() = runTest {
        chosen.value = listOf(WebEngine.byId("system")!!)
        assertNull(results("cats").single().url)
    }

    @Test
    fun `none disables web chips`() = runTest {
        chosen.value = listOf(WebEngine.None)
        assertEquals(emptyList<WebResult>(), results("cats"))
    }

    @Test
    fun `blank text gives no chip`() = runTest {
        assertEquals(emptyList<WebResult>(), results("   "))
    }

    @Test
    fun `a bang is one chip for that site even when no engine is selected`() = runTest {
        chosen.value = listOf(WebEngine.None)
        val chip = results("!yt cats").single()
        assertEquals("bang:yt", chip.engine.id)
        assertEquals("YouTube", chip.engine.name)
        assertEquals("https://www.youtube.com/results?search_query=cats", chip.url)
        assertEquals(emptyList<WebResult>(), results("cats"))
    }

    @Test
    fun `a bang with no query opens nothing and an unknown bang stays a normal search`() = runTest {
        assertEquals(emptyList<WebResult>(), results("!yt"))
        assertEquals("duckduckgo", results("!nope cats").single().engine.id)
    }
}
