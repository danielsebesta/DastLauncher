package dev.sebesta.dastlauncher.data.search.rank

import dev.sebesta.dastlauncher.data.search.support.TestApp
import dev.sebesta.dastlauncher.data.search.support.rankApps
import dev.sebesta.dastlauncher.data.search.support.titles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What the user has typed comes first: a prefix ranks above an initials match, and a weak letters-in-order match never
 * climbs over it, whatever the usage (rules 20, 25 and I3). Typing "ca" on the phone surfaced unrelated apps first.
 */
class PrefixRankingTest {
    @Test
    fun `ca finds Calculator, Calendar and Camera before anything less related`() {
        val apps = listOf(
            TestApp("Calculator"),
            TestApp("Calendar"),
            TestApp("Camera"),
            TestApp("Chat App"),
        )

        assertEquals(listOf("Camera", "Calendar", "Calculator", "Chat App"), rankApps("ca", apps).titles())
    }

    @Test
    fun `the shorter name comes first among prefixes`() {
        val apps = listOf(TestApp("Calculator"), TestApp("Camera"), TestApp("Calendar"))

        assertEquals(listOf("Camera", "Calendar", "Calculator"), rankApps("ca", apps).titles())
    }

    @Test
    fun `an initials match stays behind every prefix`() {
        val apps = listOf(TestApp("Chat App"), TestApp("Camera"))

        assertEquals(listOf("Camera", "Chat App"), rankApps("ca", apps).titles())
    }

    @Test
    fun `heavy use does not lift a letters-in-order match above a prefix`() {
        val apps = listOf(TestApp("Calm", level = 5), TestApp("Camera"))

        assertEquals(listOf("Camera", "Calm"), rankApps("cam", apps).titles())
    }

    @Test
    fun `a two-letter text reaches no substring match`() {
        val apps = listOf(TestApp("Ascal"))

        assertTrue(rankApps("ca", apps).isEmpty())
    }

    @Test
    fun `an exact match is first whatever the usage`() {
        val apps = listOf(TestApp("Cam", level = 0), TestApp("Camera", level = 5), TestApp("Camcorder", level = 4))

        assertEquals("Cam", rankApps("cam", apps).titles().first())
    }
}
