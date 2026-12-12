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
            listOf("DuckDuckGo", "Startpage", "Brave Search", "Google", "Bing", "Seznam", "System web search"),
            WebEngine.Defaults.map { it.name },
        )
        assertTrue(WebEngine.Defaults.dropLast(1).all { WebEngine.isValidAddress(it.address!!) })
    }

    @Test
    fun `the system web search takes the text itself`() {
        assertNull(WebEngine.Defaults.last().urlFor("kočka"))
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
