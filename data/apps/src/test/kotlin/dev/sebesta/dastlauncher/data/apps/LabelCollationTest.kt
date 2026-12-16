package dev.sebesta.dastlauncher.data.apps

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29, 37])
class LabelCollationTest {
    private fun collation(languages: String, toLatin: Boolean = true) = LabelCollation(
        languages.split(",").map(Locale::forLanguageTag),
        if (toLatin) LabelCollation.systemTransliterator() else null,
    )

    private fun LabelCollation.sorted(labels: List<String>) =
        labels.sortedWith { a, b -> sortKey(a).compareTo(sortKey(b)) }

    private fun SortKey.compareTo(other: SortKey): Int =
        sectionOrder.compareTo(other.sectionOrder).takeIf { it != 0 } ?: collationKey.compareTo(other.collationKey)

    @Test
    fun `labels sort in the order of the first system language`() {
        // Each row is the expected order; the input is that order reversed.
        val cases = listOf(
            "en" to listOf("Mail 2", "Mail 10", "Mail 100"),
            "en" to listOf("ebay", "eBay", "Ebook"),
            "en" to listOf("Cafe", "Café", "Cafeteria"),
            "cs" to listOf("Uložiště", "Úložiště", "Uložto"),
            "cs" to listOf("Zprávy", "Žabka", "1Password"),
            "cs" to listOf("Hry", "Chat", "Instagram"),
            "cs" to listOf("Calendar", "Cvičení", "Čtečka", "Dálnice"),
            "cs" to listOf("Rádio", "Řidič", "Spotify", "Šachy"),
            "cs,ru" to listOf("Žabka", "Чат", "Ярмарка", "1Password"),
            "en" to listOf("Zoom", "😀 Emoji", "1Password", "7 Days"),
        )

        cases.forEach { (languages, expected) ->
            assertEquals("$languages: $expected", expected, collation(languages).sorted(expected.reversed()))
        }
    }

    @Test
    fun `labels file under the section of their first letter`() {
        // language list, label, section
        val cases = listOf(
            Triple("en", "Čtečka", "C"),
            Triple("en", "Œuvre", "O"),
            Triple("en", "eBay", "E"),
            Triple("cs", "Ďumbier", "D"),
            Triple("cs", "Ťuk", "T"),
            Triple("cs", "Ůčko", "U"),
            Triple("cs", "Ěčko", "E"),
            Triple("cs", "chat", "Ch"),
            Triple("cs", "CHAT", "Ch"),
            Triple("cs", "Čaj", "Č"),
            Triple("ru", "Ёлка", "Е"),
            Triple("ru", "Ελληνικά", "E"),
            Triple("en", "1Password", "#"),
            Triple("en", "😀", "#"),
            Triple("en", "@Home", "#"),
            Triple("en", "(Beta)", "#"),
            Triple("en", "٣ أيام", "#"),
        )

        cases.forEach { (languages, label, section) ->
            assertEquals("$languages: $label", section, collation(languages).sortKey(label).section)
        }
    }

    @Test
    fun `names in other scripts go to the last section when the platform cannot transliterate them`() {
        val withoutTransliterator = collation("en", toLatin = false)

        listOf("微信", "Яндекс", "メルカリ", "Ελληνικά").forEach { label ->
            assertEquals(label, "#", withoutTransliterator.sortKey(label).section)
        }
        assertEquals("C", withoutTransliterator.sortKey("Calendar").section)
    }

    @Test
    fun `CJK names file under the Latin letter of their transliteration`() {
        val en = collation("en")

        assertEquals("W", en.sortKey("微信").section)
        assertEquals("M", en.sortKey("メルカリ").section)
        assertEquals("H", en.sortKey("한국어").section)
    }

    @Test
    fun `the Latin alphabet is always present, even in a language that does not use it first`() {
        val ru = collation("ru")

        assertEquals("Я", ru.sortKey("Яндекс").section)
        assertEquals("C", ru.sortKey("Calendar").section)
        assertEquals(listOf("Яндекс", "Calendar"), ru.sorted(listOf("Calendar", "Яндекс")))
    }

    @Test
    fun `right-to-left languages file their own initials first, in their collation, then Latin`() {
        val ar = collation("ar")
        val he = collation("he")

        assertEquals("ا", ar.sortKey("الهاتف").section)
        assertEquals("ص", ar.sortKey("صور").section)
        assertEquals("C", ar.sortKey("Chrome").section)
        assertEquals(
            listOf("الهاتف", "جهات الاتصال", "صور", "Chrome", "YouTube"),
            ar.sorted(listOf("YouTube", "صور", "Chrome", "جهات الاتصال", "الهاتف")),
        )
        assertEquals("ט", he.sortKey("טלפון").section)
        assertEquals(listOf("גלריה", "טלפון", "Chrome"), he.sorted(listOf("Chrome", "טלפון", "גלריה")))
    }
}
