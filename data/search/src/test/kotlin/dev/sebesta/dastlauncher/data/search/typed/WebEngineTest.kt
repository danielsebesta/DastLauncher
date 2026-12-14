package dev.sebesta.dastlauncher.data.search.typed

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WebEngineTest {
    private val duckDuckGo = WebEngine.Defaults.first()

    @Test
    fun `the text is percent-encoded into the address`() {
        assertEquals(
            "https://duckduckgo.com/?q=%C5%BElu%C5%A5ou%C4%8Dk%C3%BD%20k%C5%AF%C5%88%20%26%20co",
            duckDuckGo.urlFor("žluťoučký kůň & co"),
        )
        assertEquals("https://duckduckgo.com/?q=a%2Bb%3Dc%23d", duckDuckGo.urlFor("a+b=c#d"))
    }

    @Test
    fun `the engines shipped`() {
        assertEquals(
            listOf(
                "DuckDuckGo",
                "Startpage",
                "Brave Search",
                "Ecosia",
                "Google",
                "Bing",
                "Seznam",
                "System web search",
                "None",
            ),
            WebEngine.Defaults.map { it.name },
        )
        assertTrue(WebEngine.Defaults.filter { it.address != null }.all { WebEngine.isValidAddress(it.address!!) })
    }

    @Test
    fun `every engine puts the text into its own address`() {
        val urls = WebEngine.Defaults.filter { it.address != null }.associate { it.id to it.urlFor("a b") }
        assertEquals(
            mapOf(
                "duckduckgo" to "https://duckduckgo.com/?q=a%20b",
                "startpage" to "https://www.startpage.com/do/search?query=a%20b",
                "brave" to "https://search.brave.com/search?q=a%20b",
                "ecosia" to "https://www.ecosia.org/search?q=a%20b",
                "google" to "https://www.google.com/search?q=a%20b",
                "bing" to "https://www.bing.com/search?q=a%20b",
                "seznam" to "https://search.seznam.cz/?q=a%20b",
            ),
            urls,
        )
    }

    @Test
    fun `the default engine is DuckDuckGo and ids are looked up`() {
        assertEquals("duckduckgo", WebEngine.Default.id)
        assertEquals("Ecosia", WebEngine.byId("ecosia")?.name)
        assertNull(WebEngine.byId("nope"))
        assertNull(WebEngine.byId(null))
    }

    @Test
    fun `the system web search takes the text itself`() {
        assertNull(WebEngine.byId("system")!!.urlFor("kočka"))
    }

    @Test
    fun `a custom engine needs http or https and the placeholder exactly once`() {
        assertTrue(WebEngine.isValidAddress("https://example.com/?q={query}"))
        assertTrue(WebEngine.isValidAddress("http://example.com/{query}"))
        assertFalse(WebEngine.isValidAddress("https://example.com/"))
        assertFalse(WebEngine.isValidAddress("https://example.com/{query}/{query}"))
        assertFalse(WebEngine.isValidAddress("ftp://example.com/{query}"))
        assertFalse(WebEngine.isValidAddress("example.com/{query}"))
    }
}
