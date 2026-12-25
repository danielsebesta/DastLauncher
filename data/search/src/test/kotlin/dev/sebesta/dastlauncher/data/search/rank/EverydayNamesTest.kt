package dev.sebesta.dastlauncher.data.search.rank

import dev.sebesta.dastlauncher.data.search.match.MatchTier
import dev.sebesta.dastlauncher.data.search.support.TestApp
import dev.sebesta.dastlauncher.data.search.support.rankApps
import dev.sebesta.dastlauncher.data.search.support.titles
import org.junit.Assert.assertEquals
import org.junit.Test

class EverydayNamesTest {
    private val phone = listOf(
        "MojeBanka", "WhatsApp", "ČSOB Smart", "Zprávy", "Mapy.com", "Messenger", "Mobilní rozhlas", "Moje O2",
        "Seznam Zprávy", "Fotky Google", "Kalendář", "Kalkulačka", "YouTube", "YouTube Music", "Spotify", "George",
    ).map { TestApp(it) }

    private fun first(text: String) = rankApps(text, phone).first().let { it.entry.title to it.match.tier }

    @Test
    fun `parts of joined names are found as words`() {
        assertEquals("MojeBanka" to MatchTier.WordStart, first("banka"))
        assertEquals("MojeBanka" to MatchTier.WordStart, first("Banka"))
        assertEquals("WhatsApp" to MatchTier.WordStart, first("app"))
        assertEquals("ČSOB Smart" to MatchTier.WordStart, first("smart"))
        assertEquals("YouTube" to MatchTier.WordStart, first("tube"))
    }

    @Test
    fun `accents do not have to be typed`() {
        assertEquals("Zprávy" to MatchTier.Exact, first("zpravy"))
        assertEquals("ČSOB Smart" to MatchTier.Prefix, first("csob"))
        assertEquals("Kalendář" to MatchTier.Exact, first("kalendar"))
    }

    @Test
    fun `initials letters inside a name and a typo find it too`() {
        assertEquals("MojeBanka" to MatchTier.Initials, first("mb"))
        assertEquals("WhatsApp" to MatchTier.Initials, first("wa"))
        assertEquals("MojeBanka" to MatchTier.Substring, first("anka"))
        assertEquals("MojeBanka" to MatchTier.Typo, first("bnaka"))
        assertEquals(listOf("Banka"), rankApps("bnaka", listOf(TestApp("Banka"), TestApp("Mapy"))).titles())
    }

    @Test
    fun `the kind of match decides before the usage`() {
        val apps = listOf(
            TestApp("Banka"),
            TestApp("Banka na dlani", level = 1),
            TestApp("MojeBanka", level = 3),
            TestApp("Bankabanka", level = 2),
            TestApp("Srubanka", level = 5),
        )

        assertEquals(
            listOf("Banka", "Bankabanka", "Banka na dlani", "MojeBanka", "Srubanka"),
            rankApps("banka", apps).titles(),
        )
    }

    @Test
    fun `the first result stays while its name is typed to the end`() {
        for (length in 5.."mojebanka".length) assertEquals("MojeBanka", first("mojebanka".take(length)).first)
        for (length in 1.."whatsapp".length) assertEquals("WhatsApp", first("whatsapp".take(length)).first)
    }
}
