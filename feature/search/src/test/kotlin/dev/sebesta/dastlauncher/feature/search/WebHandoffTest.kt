package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The first web hand-off is blocked until that engine is acknowledged. None never sends. */
class WebHandoffTest {
    @Test
    fun `nothing is sent until that engine is acknowledged`() {
        assertEquals(WebHandoff.Ask, webHandoff("duckduckgo", emptySet()))
        assertEquals(WebHandoff.Send, webHandoff("duckduckgo", setOf("duckduckgo")))
    }

    @Test
    fun `acknowledgement of one engine does not cover another`() {
        assertEquals(WebHandoff.Ask, webHandoff("google", setOf("duckduckgo")))
    }

    @Test
    fun `the none engine never sends`() {
        assertEquals(WebHandoff.Never, webHandoff(WebEngine.None.id, emptySet()))
        assertEquals(WebHandoff.Never, webHandoff(WebEngine.None.id, setOf(WebEngine.None.id, "duckduckgo")))
        assertNull(webTargetName(WebEngine.None.id))
    }

    @Test
    fun `a bang asks on its own and the note can name the site`() {
        assertEquals(WebHandoff.Ask, webHandoff("bang:yt", setOf("duckduckgo")))
        assertEquals("YouTube", webTargetName("bang:yt"))
        assertEquals(WebHandoff.Send, webHandoff("bang:yt", setOf("bang:yt")))
        assertNull(webTargetName("nope"))
    }
}
