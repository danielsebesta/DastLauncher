package dev.sebesta.dastlauncher.data.search.normalize

import dev.sebesta.dastlauncher.data.search.support.withTransliteration
import dev.sebesta.dastlauncher.data.search.support.withoutTransliteration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Rule 14 folds accents for Latin letters, where the mark only decorates a base letter. In the other scripts a mark is
 * part of the letter: the dakuten in "が", the vowel signs in "हिन्दी". Stripping them there gave two different names
 * one compact form, so those marks are kept and only Latin keeps folding.
 */
class ScriptMarksTest {
    private fun compact(text: String, normalizer: TextNormalizer = withTransliteration) =
        normalizer.index(text).compact

    private fun words(text: String): List<String> {
        val form = withTransliteration.index(text).forms.first()
        return (0 until form.wordCount).map { word ->
            val end = if (word + 1 < form.wordCount) form.wordStartAt(word + 1) else form.compact.length
            form.compact.substring(form.wordStartAt(word), end)
        }
    }

    @Test
    fun `latin diacritics are still folded`() {
        assertEquals("sachy", compact("Šachy"))
        assertEquals("ridic", compact("Řidič"))
        assertEquals("zlutoucky", compact("Žluťoučký"))
        assertEquals("e", compact("e\u0301"))
        assertEquals("ss", compact("ß"))
    }

    @Test
    fun `text fold preserves script marks and equates Turkish i forms`() {
        val normalizer = TextNormalizer()

        assertEquals("हिन्दी", normalizer.foldText("हिन्दी"))
        assertEquals("ば", normalizer.foldText("ば"))
        assertEquals("e", normalizer.foldText("é"))
        assertEquals("isik", normalizer.foldText("Işık"))
        assertEquals(normalizer.foldText("Işık"), normalizer.foldText("ışık"))
    }

    @Test
    fun `czech text loses its accents and keeps its word boundaries`() {
        assertEquals(listOf("chytra", "domacnost"), words("Chytrá domácnost"))
        assertEquals("zpravy", compact("Zprávy"))
        assertEquals("csob", compact("ČSOB"))
    }

    @Test
    fun `devanagari keeps its vowel signs and virama`() {
        assertEquals("हिन्दी", compact("हिन्दी"))
        assertEquals(listOf("हिन्दी"), words("हिन्दी"))
        assertEquals(listOf("हिन्दी", "समाचार"), words("हिन्दी समाचार"))
    }

    @Test
    fun `hiragana and katakana keep the dakuten`() {
        assertEquals("ガ", compact("ガ"))
        assertEquals("がぎ", compact("がぎ"))
        assertEquals("カ", compact("カ"))
        assertNotEquals(compact("カ"), compact("ガ"))
        assertNotEquals(compact("は"), compact("ば"))
        assertNotEquals(compact("ハ"), compact("パ"))
        assertEquals("ぱ", compact("ぱ"))
    }

    @Test
    fun `a decomposed kana folds to the written one`() {
        assertEquals(compact("ガ"), compact("カ\u3099"))
        assertEquals(compact("ぱ"), compact("は\u309A"))
    }

    @Test
    fun `thai and arabic keep their marks`() {
        assertEquals("น้ำ", compact("น้ำ"))
        assertNotEquals(compact("น่า"), compact("น้ำ"))
        assertEquals("مُحَمَّد", compact("مُحَمَّد"))
    }

    @Test
    fun `mixed text folds the latin part and keeps the rest`() {
        assertEquals(listOf("cafe", "हिन्दी"), words("Café हिन्दी"))
        assertEquals("cafeहिन्दी", compact("Café हिन्दी"))
    }

    @Test
    fun `a kept mark stays part of the word it follows`() {
        val form = withTransliteration.index("हिन्दी समाचार").forms.first()
        assertEquals(0, form.wordStartAt(0))
        assertTrue(form.wordStartAt(1) > 0)
        assertEquals("समाचार", form.compact.substring(form.wordStartAt(1)))
    }

    @Test
    fun `highlighting maps kept marks back to the text`() {
        val form = withTransliteration.index("हिन्दी").forms.first()
        assertEquals(0, form.sourceStartAt(0))
        assertEquals("हिन्दी".length, form.sourceEndAt(form.compact.length - 1))
    }

    @Test
    fun `without transliteration a non latin name is still found as written`() {
        assertEquals("हिन्दी", compact("हिन्दी", withoutTransliteration))
        assertEquals("ガ", compact("ガ", withoutTransliteration))
        assertEquals(1, withoutTransliteration.index("हिन्दी").forms.size)
    }
}
