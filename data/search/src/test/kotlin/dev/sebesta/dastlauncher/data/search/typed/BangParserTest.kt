package dev.sebesta.dastlauncher.data.search.typed

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The bundled bang table. Prefixes are whole tokens, and a bang with no query has nothing to open. */
class BangParserTest {
    @Test
    fun `a bang keeps the site and encodes the query`() {
        val youTube = BangParser.parse("!yt cats")
        assertEquals("bang:yt", youTube?.id)
        assertEquals("YouTube", youTube?.site)
        assertEquals("cats", youTube?.query)
        assertEquals("https://www.youtube.com/results?search_query=cats", youTube?.url)

        assertEquals("Wikipedia", BangParser.parse("!w new york")?.site)
        assertEquals(
            "https://en.wikipedia.org/w/index.php?search=new%20york",
            BangParser.parse("!w new york")?.url,
        )
        assertEquals(
            "https://www.google.com/maps/search/?api=1&query=Prague",
            BangParser.parse("!maps Prague")?.url,
        )
        assertEquals(
            "https://github.com/search?q=kotlin",
            BangParser.parse("!gh kotlin")?.url,
        )
        assertEquals(
            "https://www.wolframalpha.com/input?i=a%2Bb",
            BangParser.parse("!wa a+b")?.url,
        )
    }

    @Test
    fun `the prefix is case insensitive and w is not wa`() {
        assertEquals("bang:yt", BangParser.parse("!YT Cats")?.id)
        assertEquals("cats", BangParser.parse("!yt  cats ")?.query)
        assertEquals("bang:w", BangParser.parse("!w query")?.id)
        assertEquals("bang:wa", BangParser.parse("!wa query")?.id)
        assertTrue(BangParser.known("bang:seznam"))
        assertEquals("Seznam", BangParser.siteName("bang:seznam"))
    }

    @Test
    fun `a bang with no query and an unknown prefix open nothing`() {
        assertNull(BangParser.parse("!yt")?.url)
        assertEquals("", BangParser.parse("!yt")?.query)
        assertNull(BangParser.parse("!yt   ")?.url)
        assertNull(BangParser.parse("!nope cats"))
        assertNull(BangParser.parse("cats"))
        assertNull(BangParser.siteName("nope"))
    }
}
