package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.data.search.DefaultSearchEngine
import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.SearchProvider
import dev.sebesta.dastlauncher.data.search.SearchResponse
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.ToolResult
import dev.sebesta.dastlauncher.data.search.TypedValueResult
import dev.sebesta.dastlauncher.data.search.WebResult
import dev.sebesta.dastlauncher.data.search.support.FakeAppProvider
import dev.sebesta.dastlauncher.data.search.support.ScriptedProvider
import dev.sebesta.dastlauncher.data.search.support.TestApp
import dev.sebesta.dastlauncher.data.search.support.entryResult
import dev.sebesta.dastlauncher.data.search.support.withTransliteration
import dev.sebesta.dastlauncher.data.search.tools.CalculatorResult
import dev.sebesta.dastlauncher.data.search.tools.NumberTools
import dev.sebesta.dastlauncher.data.search.typed.TypedAction
import dev.sebesta.dastlauncher.data.search.typed.TypedValue
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class ToolProvidersTest {
    private val locale = Locale.US
    private val numbers = NumberTools(locale)
    private val tools = ToolsProvider({ numbers })
    private val typed = TypedValueProvider()
    private val web = WebSearchProvider(MutableStateFlow(WebEngine.Defaults.take(2)))

    private suspend fun run(text: String, vararg extra: SearchProvider): SearchResponse =
        DefaultSearchEngine(listOf(tools, typed, web) + extra, withTransliteration).search(text).first { it.isComplete }

    private fun contact(name: String) =
        ScriptedProvider(SearchSource.Contacts) { emit(listOf(entryResult(SearchSource.Contacts, name))) }

    @Test
    fun `25 a strong app match is the best match over a contact`() = runTest {
        val apps = FakeAppProvider(listOf(TestApp("Petrol")))
        val response = run("petr", apps, contact("Petr Novák"))
        assertEquals("Petrol", (response.bestMatch as EntryResult).entry.title)
        assertEquals(listOf(SearchSource.Apps, SearchSource.Contacts), response.blocks.map { it.source })
    }

    @Test
    fun `28 a phone number gives chips and the primary chip is the best match`() = runTest {
        val response = run("777123456", FakeAppProvider(), contact("Jan Novák"))
        val chip = response.bestMatch as TypedValueResult
        assertEquals(listOf(TypedAction.Call, TypedAction.Message, TypedAction.AddContact), chip.value.actions)
        assertNull(response.blocks.firstOrNull { it.source == SearchSource.Tools })
        assertEquals(listOf(SearchSource.Contacts), response.blocks.map { it.source })
        assertEquals(
            listOf(TypedValueResult::class, WebResult::class, WebResult::class),
            response.chips.map { it::class },
        )
    }

    @Test
    fun `29 an app strong match comes before the converter`() = runTest {
        val apps = FakeAppProvider(listOf(TestApp("3D Viewer")))
        val response = run("3d", apps)
        assertEquals("3D Viewer", (response.bestMatch as EntryResult).entry.title)
        val tool = response.blocks.first { it.source == SearchSource.Tools }.results.single()
        assertEquals("72 h", (tool as ToolResult.Conversion).result.lines.first().text)
        assertEquals(listOf(SearchSource.Apps, SearchSource.Tools), response.blocks.map { it.source })
    }

    @Test
    fun `29 an answer that was asked for comes before a strong app`() = runTest {
        val apps = FakeAppProvider(listOf(TestApp("2048"), TestApp("3D to Print")))
        listOf("20*4", "3d to h", "20% of 4", "0x20", "4 to bin").forEach { text ->
            val response = run(text, apps)
            assertTrue("'$text'", response.bestMatch is ToolResult)
            assertEquals("'$text'", SearchSource.Tools, response.blocks.first().source)
        }
        assertEquals(listOf(SearchSource.Tools, SearchSource.Apps), run("20*4", apps).blocks.map { it.source })
    }

    @Test
    fun `a calculation is the best match without an app`() = runTest {
        val response = run("2+2", FakeAppProvider(listOf(TestApp("Chrome"))))
        val calculation = response.bestMatch as ToolResult.Calculation
        assertEquals("4", (calculation.result as CalculatorResult.Value).text)
    }

    @Test
    fun `a phone number is never a calculation`() = runTest {
        assertTrue(run("777-123-456").blocks.none { it.source == SearchSource.Tools })
        assertTrue(run("100-50").blocks.any { it.source == SearchSource.Tools })
        val phone = (run("112").bestMatch as TypedValueResult).value
        assertEquals(TypedValue.PhoneNumber("112"), phone)
    }

    @Test
    fun `a comparison is a boolean calculation and a unit target still converts`() = runTest {
        val comparison = run("1 < 2")
        val answer = (comparison.bestMatch as ToolResult.Calculation).result
        assertEquals(true, (answer as CalculatorResult.BooleanValue).value)

        val conversion = run("5 km > mi")
        assertTrue(
            conversion.blocks.first { it.source == SearchSource.Tools }
                .results.single() is ToolResult.Conversion,
        )
    }

    @Test
    fun `a failed calculation is shown in place of the result`() = runTest {
        val response = run("5/0")
        val result = (response.bestMatch as ToolResult.Calculation).result
        assertTrue(result is CalculatorResult.Failure)
    }

    @Test
    fun `the calculator option hides a calculation and leaves a conversion`() = runTest {
        val off = ToolsProvider({ numbers }, MutableStateFlow(false))
        val calculation = DefaultSearchEngine(listOf(off), withTransliteration).search("2+2").first { it.isComplete }
        assertTrue(calculation.blocks.none { it.source == SearchSource.Tools })

        val conversion = DefaultSearchEngine(listOf(off), withTransliteration)
            .search("5 km > mi")
            .first { it.isComplete }
        assertTrue(conversion.blocks.single().results.single() is ToolResult.Conversion)
    }

    @Test
    fun `when nothing matches the default web chip is the best match`() = runTest {
        val response = run("zzqx", FakeAppProvider(listOf(TestApp("Chrome"))))
        assertTrue(response.blocks.isEmpty())
        assertEquals("duckduckgo", (response.bestMatch as WebResult).engine.id)
    }

    @Test
    fun `a url gets an open chip and a web chip per engine`() = runTest {
        val response = run("ahoj.cz")
        assertEquals(TypedValue.Url("https://ahoj.cz"), (response.chips.first() as TypedValueResult).value)
        assertEquals(3, response.chips.size)
        assertEquals("https://duckduckgo.com/?q=ahoj.cz", (response.chips[1] as WebResult).url)
    }
}
