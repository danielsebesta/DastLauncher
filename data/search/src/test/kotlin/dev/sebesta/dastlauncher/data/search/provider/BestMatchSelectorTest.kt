package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.data.search.BestMatchSelector
import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.ToolResult
import dev.sebesta.dastlauncher.data.search.TypedValueResult
import dev.sebesta.dastlauncher.data.search.WebResult
import dev.sebesta.dastlauncher.data.search.match.MatchTier
import dev.sebesta.dastlauncher.data.search.support.entryResult
import dev.sebesta.dastlauncher.data.search.tools.CalculatorResult
import dev.sebesta.dastlauncher.data.search.tools.ConversionLine
import dev.sebesta.dastlauncher.data.search.tools.ConversionResult
import dev.sebesta.dastlauncher.data.search.typed.TypedValue
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BestMatchSelectorTest {
    private fun strong(source: SearchSource, title: String) = entryResult(source, title, MatchTier.Prefix)

    private fun weak(source: SearchSource, title: String) = entryResult(source, title, MatchTier.Substring)

    private val tool = ToolResult.Calculation(CalculatorResult.Value("1+1", "2"))
    private val typed = TypedValueResult(TypedValue.PhoneNumber("777123456"))
    private val web = WebResult(WebEngine.Defaults.first(), "https://duckduckgo.com/?q=x")

    private fun best(vararg rows: Pair<SearchSource, SearchResult>, instantOnly: Boolean = false): SearchResult? =
        BestMatchSelector.select(rows.groupBy({ it.first }, { it.second }), instantOnly)

    private val everything = arrayOf(
        SearchSource.Apps to strong(SearchSource.Apps, "app"),
        SearchSource.Tools to tool,
        SearchSource.Shortcuts to strong(SearchSource.Shortcuts, "shortcut"),
        SearchSource.Settings to strong(SearchSource.Settings, "setting"),
        SearchSource.TypedValues to typed,
        SearchSource.Contacts to strong(SearchSource.Contacts, "contact"),
        SearchSource.Calendar to strong(SearchSource.Calendar, "event"),
        SearchSource.Files to strong(SearchSource.Files, "file"),
        SearchSource.Web to web,
    )

    @Test
    fun `each candidate wins once the ones before it are missing`() {
        val expected = listOf("calc", "app", "shortcut", "setting", "typed", "contact", "event", "file", "web")
        val order = listOf(
            SearchSource.Tools, SearchSource.Apps, SearchSource.Shortcuts, SearchSource.Settings,
            SearchSource.TypedValues, SearchSource.Contacts, SearchSource.Calendar, SearchSource.Files,
            SearchSource.Web,
        )
        order.forEachIndexed { index, source ->
            val remaining = everything.filter { it.first in order.drop(index) }.toTypedArray()
            val winner = best(*remaining)
            assertEquals(source, winner?.source)
            assertEquals(expected[index], label(winner))
        }
    }

    private fun label(result: SearchResult?): String = when (result) {
        is ToolResult -> "calc"
        is TypedValueResult -> "typed"
        is WebResult -> "web"
        is dev.sebesta.dastlauncher.data.search.CommandResult -> "command"
        is dev.sebesta.dastlauncher.data.search.EntryResult -> result.entry.title
        null -> "none"
    }

    @Test
    fun `a quantity nobody asked to convert waits behind a strong app`() {
        val quantity =
            SearchSource.Tools to ToolResult.Conversion(ConversionResult("3 d", listOf(ConversionLine("72", "h"))))
        assertEquals("app", label(best(quantity, SearchSource.Apps to strong(SearchSource.Apps, "app"))))
        assertEquals("calc", label(best(quantity, SearchSource.Apps to weak(SearchSource.Apps, "app"))))
    }

    @Test
    fun `a weak app comes after strong matches of contacts, events and files`() {
        val weakApp = SearchSource.Apps to weak(SearchSource.Apps, "ReVanced")
        assertEquals("Eva", label(best(weakApp, SearchSource.Contacts to strong(SearchSource.Contacts, "Eva"))))
        assertEquals("ReVanced", label(best(weakApp, SearchSource.Contacts to weak(SearchSource.Contacts, "Eva"))))
    }

    @Test
    fun `the first weak match after the weak app follows the source order`() {
        val rows = arrayOf(
            SearchSource.Files to weak(SearchSource.Files, "file"),
            SearchSource.Contacts to weak(SearchSource.Contacts, "contact"),
            SearchSource.Settings to weak(SearchSource.Settings, "setting"),
            SearchSource.Web to web,
        )
        assertEquals("setting", label(best(*rows)))
        assertEquals("contact", label(best(*rows.filter { it.first != SearchSource.Settings }.toTypedArray())))
    }

    @Test
    fun `only the first row of a block is a candidate`() {
        val rows = arrayOf(
            SearchSource.Apps to weak(SearchSource.Apps, "weak first"),
            SearchSource.Apps to strong(SearchSource.Apps, "strong second"),
        )
        assertEquals("weak first", label(best(*rows)))
    }

    @Test
    fun `instant candidates alone decide without waiting for streaming sources`() {
        val rows = arrayOf(SearchSource.Apps to weak(SearchSource.Apps, "ReVanced"))
        assertNull(best(*rows, instantOnly = true))
        assertEquals("app", label(best(SearchSource.Apps to strong(SearchSource.Apps, "app"), instantOnly = true)))
    }

    @Test
    fun `nothing matching and no web chip gives no best match`() {
        assertNull(best())
    }
}
