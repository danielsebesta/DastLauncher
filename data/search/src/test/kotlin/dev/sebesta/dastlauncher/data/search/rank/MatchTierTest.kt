package dev.sebesta.dastlauncher.data.search.rank

import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchField
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.FieldMatch
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.search.match.MatchRange
import dev.sebesta.dastlauncher.data.search.match.MatchTier
import dev.sebesta.dastlauncher.data.search.support.withTransliteration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MatchTierTest {
    private fun match(
        text: String,
        name: String,
        source: SearchSource = SearchSource.Apps,
        fields: List<SearchField> = emptyList(),
    ): FieldMatch? {
        val entry = IndexedEntry(SearchEntry(source, name, name, fields = fields), withTransliteration)
        return EntryMatcher.match(SearchQuery(text, withTransliteration).name, entry)
    }

    private fun tier(text: String, name: String, source: SearchSource = SearchSource.Apps) =
        match(text, name, source)?.tier

    @Test
    fun `each tier of the table in 2_4`() {
        assertEquals(MatchTier.Exact, tier("maps", "Maps"))
        assertEquals(MatchTier.Prefix, tier("chr", "Chrome"))
        assertEquals(MatchTier.WordStart, tier("maps", "Google Maps"))
        assertEquals(MatchTier.Initials, tier("gm", "Google Maps"))
        assertEquals(MatchTier.Substring, tier("book", "Facebook"))
        assertEquals(MatchTier.LettersInOrder, tier("cmr", "Camera"))
    }

    @Test
    fun `a word start may run on into the following words`() {
        assertEquals(MatchTier.WordStart, tier("mapsde", "Google Maps Desktop"))
        assertEquals(MatchTier.WordStart, tier("mapsdesktop", "Google Maps Desktop"))
    }

    @Test
    fun `initials may start at any word and need not reach the last one`() {
        assertEquals(MatchTier.Initials, tier("md", "Google Maps Desktop"))
        assertEquals(MatchTier.Initials, tier("gm", "Google Maps Desktop"))
        assertNull(tier("gd", "Google Maps Desktop"))
    }

    @Test
    fun `initials need two characters`() {
        assertNull(tier("m", "Google Maps Desktop").takeIf { it == MatchTier.Initials })
        assertEquals(MatchTier.WordStart, tier("m", "Google Maps"))
    }

    @Test
    fun `a one character text uses tiers 1 to 3 only`() {
        assertNull(tier("k", "Slack"))
        assertEquals(MatchTier.Exact, tier("k", "K"))
        assertEquals(MatchTier.Prefix, tier("k", "Keep"))
    }

    @Test
    fun `substring and letters in order need three characters`() {
        assertNull(tier("ac", "Slack"))
        assertEquals(MatchTier.Substring, tier("lac", "Slack"))
    }

    @Test
    fun `letters in order is for apps only`() {
        assertEquals(MatchTier.LettersInOrder, tier("cmr", "Camera"))
        assertNull(tier("cmr", "Camera", SearchSource.Contacts))
    }

    @Test
    fun `letters in order must start with the first letter`() {
        assertNull(tier("amr", "Camera"))
    }

    @Test
    fun `camel case and digits make word starts`() {
        assertEquals(MatchTier.WordStart, tier("app", "WhatsApp"))
        assertEquals(MatchTier.WordStart, tier("reader", "PDFReader"))
        assertEquals(MatchTier.Initials, tier("pr", "PDFReader"))
        assertEquals(MatchTier.WordStart, tier("viewer", "3D Viewer"))
    }

    @Test
    fun `the package name is the weak last tier and only for package fields`() {
        val fields = listOf(SearchField("com.android.camera", FieldRole.Package))
        assertEquals(MatchTier.PackageName, match("camera", "Fotoaparát", fields = fields)?.tier)
        assertNull(match("cam", "Fotoaparát", fields = listOf(SearchField("com.camera.app", FieldRole.Package))))
        assertNull(match("ca", "Fotoaparát", fields = fields))
    }

    @Test
    fun `an item takes the better tier of its shown and original names`() {
        val fields = listOf(SearchField("Signal", FieldRole.Other))
        val result = match("signal", "Chat", fields = fields)
        assertEquals(MatchTier.Exact, result?.tier)
        assertEquals(1, result?.fieldIndex)
        assertEquals(0, match("chat", "Chat", fields = fields)?.fieldIndex)
    }

    @Test
    fun `highlight ranges lie in the text as written`() {
        assertEquals(listOf(MatchRange(0, 3)), match("chr", "Chrome")?.ranges)
        assertEquals(listOf(MatchRange(7, 11)), match("maps", "Google Maps")?.ranges)
        assertEquals(listOf(MatchRange(0, 1), MatchRange(7, 8)), match("gm", "Google Maps")?.ranges)
        assertEquals(listOf(MatchRange(0, 1), MatchRange(2, 3)), match("cmr", "Camera")?.ranges?.take(2))
        assertEquals(listOf(MatchRange(4, 8)), match("book", "Facebook")?.ranges)
    }

    @Test
    fun `highlighting survives accents and separators in the name`() {
        assertEquals(listOf(MatchRange(0, 5)), match("sachy", "Šachy")?.ranges)
        assertEquals(listOf(MatchRange(0, 9)), match("googlema", "Google-Maps")?.ranges)
    }

    @Test
    fun `a match on a transliteration has nothing to highlight`() {
        val result = match("telegram", "Телеграм")
        assertEquals(MatchTier.Exact, result?.tier)
        assertEquals(emptyList<MatchRange>(), result?.ranges)
    }

    @Test
    fun `position is by word and then by character`() {
        val maps = match("maps", "Google Maps")
        assertEquals(1, maps?.word)
        assertEquals(6, maps?.character)
    }

    @Test
    fun `text without letters or digits matches nothing`() {
        val query = SearchQuery("--", withTransliteration)
        assertEquals(false, query.isMatchable)
    }
}
