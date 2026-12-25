package dev.sebesta.dastlauncher.data.search.rank

import dev.sebesta.dastlauncher.data.search.Availability
import dev.sebesta.dastlauncher.data.search.HiddenLevel
import dev.sebesta.dastlauncher.data.search.support.TestApp
import dev.sebesta.dastlauncher.data.search.support.czech
import dev.sebesta.dastlauncher.data.search.support.rankApps
import dev.sebesta.dastlauncher.data.search.support.titles
import dev.sebesta.dastlauncher.data.usage.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Test

class RankingExamplesTest {
    private fun check(text: String, apps: List<TestApp>, expected: List<String>) =
        assertEquals("text '$text'", expected, rankApps(text, apps).titles())

    private fun names(vararg names: String) = names.map { TestApp(it) }

    @Test
    fun `1 one letter uses tiers 1 to 3 only`() = check(
        "c",
        names("Chrome", "ČT sport", "Google Chat", "Slack"),
        listOf("ČT sport", "Chrome", "Google Chat"),
    )

    @Test
    fun `2 two letters are too few for a substring`() = check(
        "ch",
        names("Chrome", "ČHMÚ", "Chess", "Šachy"),
        listOf("ČHMÚ", "Chess", "Chrome"),
    )

    @Test
    fun `3 case and accents are ignored however the text is typed`() {
        for (text in listOf("sachy", "šachy", "SACHY", "Šachy")) {
            check(text, names("Šachy", "Chess"), listOf("Šachy"))
        }
    }

    @Test
    fun `4 exact then prefix then word start`() = check(
        "zpravy",
        names("Seznam Zprávy", "Zprávy iDNES", "Zprávy"),
        listOf("Zprávy", "Zprávy iDNES", "Seznam Zprávy"),
    )

    @Test
    fun `5 prefixes by the alphabet then initials`() = check(
        "wa",
        names("WhatsApp", "Wallet", "Waze"),
        listOf("Wallet", "Waze", "WhatsApp"),
    )

    @Test
    fun `6 usage orders equal matches and never lifts a worse one`() = check(
        "wa",
        listOf(TestApp("WhatsApp", 4), TestApp("Waze", 1), TestApp("Wallet", 0)),
        listOf("Waze", "Wallet", "WhatsApp"),
    )

    @Test
    fun `7 a favourite comes first among equal matches used as much`() = check(
        "wa",
        listOf(TestApp("WhatsApp"), TestApp("Waze", isFavourite = true), TestApp("Wallet")),
        listOf("Waze", "Wallet", "WhatsApp"),
    )

    @Test
    fun `8 an exact match is first whatever the usage`() = check(
        "maps",
        listOf(TestApp("Organic Maps", 5), TestApp("Maps"), TestApp("Mapy.cz")),
        listOf("Maps", "Organic Maps", "Mapy.cz"),
    )

    @Test
    fun `9 a typo match ranks after the prefix`() =
        check("mapy", names("Mapy.cz", "Maps"), listOf("Mapy.cz", "Maps"))

    @Test
    fun `10 a prefix comes before initials whatever the usage`() = check(
        "yt",
        listOf(TestApp("YouTube", 4), TestApp("YouTube Music", 2), TestApp("YT Kids")),
        listOf("YT Kids", "YouTube", "YouTube Music"),
    )

    @Test
    fun `11 two initials matches are equal down to the alphabet`() = check(
        "gm",
        names("Google Meet", "Google Maps", "Gmail"),
        listOf("Gmail", "Google Maps", "Google Meet"),
    )

    @Test
    fun `12 ch offers the initial c`() = check(
        "cd",
        names("Chytrá domácnost", "CD přehrávač"),
        listOf("CD přehrávač", "Chytrá domácnost"),
    )

    @Test
    fun `13 ch is one initial`() =
        check("chd", names("Chytrá domácnost", "CD přehrávač"), listOf("Chytrá domácnost"))

    @Test
    fun `14 heavy use does not lift a weak match over a strong one`() = check(
        "book",
        listOf(TestApp("Facebook", 5), TestApp("Play Books"), TestApp("Booking")),
        listOf("Booking", "Play Books", "Facebook"),
    )

    @Test
    fun `15 a skipped letter is forgiven`() = check("gogle", names("Google"), listOf("Google"))

    @Test
    fun `16 swapped letters are one edit`() = check("googel", names("Google"), listOf("Google"))

    @Test
    fun `17 swapped letters in a long name are one edit`() =
        check("whtasapp", names("WhatsApp"), listOf("WhatsApp"))

    @Test
    fun `18 letters in order within twice the text length`() =
        check("cmr", names("Camera", "Chrome"), listOf("Camera"))

    @Test
    fun `19 letters in order that need too long a stretch do not match`() =
        check("tgm", names("Telegram"), emptyList())

    @Test
    fun `20 a match on the shown name comes before one on the original name`() {
        val ranked = rankApps("sig", listOf(TestApp("Chat", original = "Signal"), TestApp("Sigma Calc")))
        assertEquals(listOf("Sigma Calc", "Chat"), ranked.titles())
    }

    @Test
    fun `21 a search-only app ranks like any other`() = check(
        "geo",
        listOf(TestApp("Geocaching"), TestApp("George", hidden = HiddenLevel.SearchOnly)),
        listOf("Geocaching", "George"),
    )

    @Test
    fun `22 a never-shown app is not found even by its exact name`() = check(
        "tinder",
        listOf(TestApp("Tinder", hidden = HiddenLevel.Never)),
        emptyList(),
    )

    @Test
    fun `23 a paused work app sorts after the personal one among equals`() {
        val work = TestApp("Outlook", profile = ProfileKind.Work, availability = Availability.Paused)
        val personal = TestApp("Outlook")
        val ranked = rankApps("outl", listOf(work, personal))
        assertEquals(listOf(ProfileKind.Personal, ProfileKind.Work), ranked.map { it.entry.profile })
    }

    @Test
    fun `24 the package name is a weak match`() {
        val fotoaparat = TestApp("Fotoaparát", packageName = "com.android.camera")
        check("camera", listOf(fotoaparat, TestApp("Open Camera")), listOf("Open Camera", "Fotoaparát"))
    }

    @Test
    fun `a paused work app ranks after a suspended-free personal one even with more use`() {
        val work = TestApp("Outlook", level = 0, profile = ProfileKind.Work, availability = Availability.Suspended)
        val ranked = rankApps("outlook", listOf(work, TestApp("Outlook")))
        assertEquals(ProfileKind.Personal, ranked.first().entry.profile)
    }

    @Test
    fun `private space apps rank on text alone`() {
        val private = TestApp("Waze", level = 5, profile = ProfileKind.Private)
        val ranked = rankApps("wa", listOf(TestApp("Wallet", level = 1), private))
        assertEquals(listOf("Wallet", "Waze"), ranked.titles())
        assertEquals(0.0, ranked.last().usage, 0.0)
    }

    @Test
    fun `czech collation puts ch after h when the rest ties`() {
        val apps = listOf(TestApp("Ach"), TestApp("Aci"))
        assertEquals(listOf("Aci", "Ach"), rankApps("a", apps, locale = czech).titles())
        assertEquals(listOf("Ach", "Aci"), rankApps("a", apps, locale = java.util.Locale.ENGLISH).titles())
    }

    @Test
    fun `transliterated names are found by latin and cyrillic text`() {
        val apps = listOf(TestApp("Телеграм"))
        assertEquals(listOf("Телеграм"), rankApps("telegram", apps).titles())
        assertEquals(listOf("Телеграм"), rankApps("теле", apps).titles())
    }
}
