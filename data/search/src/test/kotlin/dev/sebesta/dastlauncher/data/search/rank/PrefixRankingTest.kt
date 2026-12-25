package dev.sebesta.dastlauncher.data.search.rank

import dev.sebesta.dastlauncher.data.search.support.TestApp
import dev.sebesta.dastlauncher.data.search.support.rankApps
import dev.sebesta.dastlauncher.data.search.support.titles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrefixRankingTest {
    @Test
    fun `ca finds Calculator, Calendar and Camera before anything less related`() {
        val apps = listOf(
            TestApp("Calculator"),
            TestApp("Calendar"),
            TestApp("Camera"),
            TestApp("Chat App"),
        )

        assertEquals(listOf("Calculator", "Calendar", "Camera", "Chat App"), rankApps("ca", apps).titles())
    }

    @Test
    fun `equal prefixes come by use, then favourites, then the alphabet`() {
        val apps = listOf(
            TestApp("Calculator"),
            TestApp("Calendar"),
            TestApp("Camera", isFavourite = true),
            TestApp("Car", level = 1),
        )

        assertEquals(listOf("Car", "Camera", "Calculator", "Calendar"), rankApps("ca", apps).titles())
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
