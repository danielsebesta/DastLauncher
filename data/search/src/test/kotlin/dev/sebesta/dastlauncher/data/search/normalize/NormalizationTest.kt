package dev.sebesta.dastlauncher.data.search.normalize

import dev.sebesta.dastlauncher.data.search.support.withTransliteration
import dev.sebesta.dastlauncher.data.search.support.withoutTransliteration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NormalizationTest {
    private fun compact(text: String, normalizer: TextNormalizer = withTransliteration) =
        normalizer.index(text).forms.map { it.compact }

    private fun wordStarts(text: String): List<Int> =
        withTransliteration.index(text).forms.first().let { form -> (0 until form.wordCount).map(form::wordStartAt) }

    private fun words(text: String): List<String> {
        val form = withTransliteration.index(text).forms.first()
        return (0 until form.wordCount).map { word ->
            val end = if (word + 1 < form.wordCount) form.wordStartAt(word + 1) else form.compact.length
            form.compact.substring(form.wordStartAt(word), end)
        }
    }

    @Test
    fun `case is ignored`() {
        assertEquals(listOf("sachy"), compact("SACHY"))
        assertEquals(listOf("sachy"), compact("sachy"))
    }

    @Test
    fun `accents are ignored in both directions`() {
        assertEquals(listOf("sachy"), compact("Šachy"))
        assertEquals(listOf("chmu"), compact("ČHMÚ"))
        assertEquals(listOf("chytradomacnost"), compact("Chytrá domácnost"))
        assertEquals(listOf("zpravy"), compact("Zprávy"))
        assertEquals(compact("Šachy"), compact("šachy"))
    }

    @Test
    fun `decomposed accents fold like composed ones`() {
        assertEquals(listOf("sachy"), compact("S\u030Cachy"))
        assertEquals(listOf("sachy"), compact("\u0160achy"))
    }

    @Test
    fun `letters that do not decompose are mapped`() {
        assertEquals(listOf("strasse"), compact("Straße"))
        assertEquals(listOf("o"), compact("ø"))
        assertEquals(listOf("lodz"), compact("Łódź"))
        assertEquals(listOf("d"), compact("đ"))
        assertEquals(listOf("aerodrom"), compact("Ærodrom"))
        assertEquals(listOf("oeuvre"), compact("œuvre"))
        assertEquals(listOf("istanbul"), compact("ıstanbul"))
        assertEquals(listOf("istanbul"), compact("İstanbul"))
    }

    @Test
    fun `separators are ignored but digits are kept`() {
        assertEquals(listOf("googlemaps"), compact("Google Maps"))
        assertEquals(compact("google maps"), compact("google-maps"))
        assertEquals(compact("google maps"), compact("googlemaps"))
        assertEquals(listOf("mapycz"), compact("Mapy.cz"))
        assertEquals(listOf("1password"), compact("1Password"))
        assertEquals(listOf("3dviewer"), compact("3D Viewer"))
    }

    @Test
    fun `text without letters or digits has an empty compact form`() {
        assertTrue(withTransliteration.index("  - ! ").isEmpty)
        assertTrue(withTransliteration.index("😀").isEmpty)
    }

    @Test
    fun `word boundaries follow rule 16`() {
        assertEquals(listOf("whats", "app"), words("WhatsApp"))
        assertEquals(listOf("pdf", "reader"), words("PDFReader"))
        assertEquals(listOf("csob"), words("ČSOB"))
        assertEquals(listOf("google", "maps"), words("Google Maps"))
        assertEquals(listOf("google", "maps"), words("google-maps"))
        assertEquals(listOf("3", "d", "viewer"), words("3D Viewer"))
        assertEquals(listOf("mail", "2"), words("Mail2"))
        assertEquals(listOf("youtube".substring(0, 3), "tube"), words("YouTube"))
        assertEquals(listOf("mapy", "cz"), words("Mapy.cz"))
    }

    @Test
    fun `czech ch offers both initials`() {
        val form = withTransliteration.index("Chytrá domácnost").forms.first()
        assertEquals(listOf("c", "ch"), form.initialsAt(0).toList())
        assertEquals(listOf("d"), form.initialsAt(1).toList())
        val other = withTransliteration.index("Chrome").forms.first()
        assertEquals(listOf("c", "ch"), other.initialsAt(0).toList())
        assertEquals(listOf("c"), withTransliteration.index("Camera").forms.first().initialsAt(0).toList())
    }

    @Test
    fun `cyrillic names are indexed as written and transliterated`() {
        val forms = compact("Телеграм")
        assertEquals(listOf("телеграм", "telegram"), forms)
        assertEquals(listOf("cat"), compact("Чат").drop(1).map { it.replace("č", "c") })
    }

    @Test
    fun `without transliteration a cyrillic name is indexed as written only`() {
        assertEquals(listOf("телеграм"), compact("Телеграм", withoutTransliteration))
    }

    @Test
    fun `a failing transliterator falls back to accent folding alone`() {
        val failing = TextNormalizer { throw IllegalArgumentException("no such transliterator") }
        assertEquals(listOf("телеграм"), compact("Телеграм", failing))
    }

    @Test
    fun `latin names are not transliterated a second time`() {
        assertEquals(1, withTransliteration.index("Šachy").forms.size)
    }
}
