package dev.sebesta.dastlauncher.data.search.rank

import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.MatchTier
import dev.sebesta.dastlauncher.data.search.support.TestApp
import dev.sebesta.dastlauncher.data.search.support.rankApps
import dev.sebesta.dastlauncher.data.search.support.rankEntries
import dev.sebesta.dastlauncher.data.search.support.titles
import dev.sebesta.dastlauncher.data.search.support.toEntry
import dev.sebesta.dastlauncher.data.usage.UsageSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The typo tolerance: a name the user half-remembers is found, but it never pushes aside a name the text spells.
 * Exact, prefix and word-start matches come first, then the cleaner weak matches, then the typo matches with the
 * fewest edits. Most examples use contacts, because apps reach the letters-in-order tier before any typo.
 */
class TypoRankingTest {
    private fun contacts(vararg names: String) = names.map { TestApp(it, id = it).toEntry(SearchSource.Contacts) }

    private fun contactRanks(text: String, vararg names: String) =
        rankEntries(text, contacts(*names), UsageSnapshot.Empty)

    @Test
    fun `a prefix always beats a typo whatever the usage`() {
        val apps = listOf(TestApp("Maps", level = 5), TestApp("Mapy.cz"))
        assertEquals(listOf("Mapy.cz", "Maps"), rankApps("mapy", apps).titles())
    }

    @Test
    fun `a word start always beats a typo`() {
        val apps = listOf(TestApp("Google Maps", level = 5), TestApp("Maps"))
        assertEquals(listOf("Google Maps", "Maps"), rankApps("mapy", apps).titles())
    }

    @Test
    fun `a typo never climbs over a substring match whatever its usage`() {
        val apps = listOf(TestApp("Facebook"), TestApp("Boox", level = 5))
        assertEquals(listOf("Facebook", "Boox"), rankApps("book", apps).titles())
    }

    @Test
    fun `a typo is a weak match`() {
        val ranked = contactRanks("nvak", "Novák")
        assertEquals(listOf("Novák"), ranked.titles())
        assertEquals(MatchTier.Typo, ranked.single().match.tier)
        assertFalse(ranked.single().isStrong)
    }

    @Test
    fun `two swapped letters are one edit`() {
        val ranked = contactRanks("whtasapp", "WhatsApp")
        assertEquals(listOf("WhatsApp"), ranked.titles())
        assertEquals(1, ranked.single().match.distance)
    }

    @Test
    fun `the fewest edits come first`() {
        val ranked = contactRanks("chromium", "Chroomum", "Chromum")
        assertEquals(listOf("Chromum", "Chroomum"), ranked.titles())
        assertEquals(listOf(1, 2), ranked.map { it.match.distance })
    }

    @Test
    fun `fewer than four letters tolerate no typo`() {
        assertTrue(contactRanks("mqp", "Maps").isEmpty())
        assertTrue(contactRanks("geq", "Google").isEmpty())
        assertTrue(contactRanks("teqgram", "Telegram").isEmpty())
    }

    @Test
    fun `four letters tolerate one edit and not two`() {
        assertEquals(listOf("Cafe"), contactRanks("cafw", "Cafe").titles())
        assertTrue(contactRanks("caxw", "Cafe").isEmpty())
    }

    @Test
    fun `from eight letters two edits are tolerated`() {
        val ranked = contactRanks("telgramm", "Telegram")
        assertEquals(listOf("Telegram"), ranked.titles())
        assertEquals(2, ranked.single().match.distance)
    }

    @Test
    fun `a typo finds the word it nearly spells in a longer name`() {
        val ranked = contactRanks("nvak", "Jan Novák")
        assertEquals(listOf("Jan Novák"), ranked.titles())
        assertEquals(1, ranked.single().match.word)
    }

    @Test
    fun `an unrelated name is not found`() {
        assertTrue(contactRanks("wikipedia", "WhatsApp", "Camera").isEmpty())
    }

    @Test
    fun `a typo match highlights the stretch it nearly spells`() {
        val ranked = contactRanks("nvak", "Novák")
        assertEquals(listOf(0 until 5), ranked.single().match.ranges.map { it.start until it.end })
    }

    @Test
    fun `a skipped letter is still the better tier than a typo`() {
        assertEquals(MatchTier.LettersInOrder, rankApps("gogle", listOf(TestApp("Google"))).single().match.tier)
    }

    @Test
    fun `a settings row tolerates a typo too`() {
        val settings = listOf(TestApp("Bluetooth", id = "bluetooth").toEntry(SearchSource.Settings))
        val ranked = rankEntries("blutooth", settings, UsageSnapshot.Empty)
        assertEquals(listOf("Bluetooth"), ranked.titles())
        assertEquals(MatchTier.Typo, ranked.single().match.tier)
    }
}
