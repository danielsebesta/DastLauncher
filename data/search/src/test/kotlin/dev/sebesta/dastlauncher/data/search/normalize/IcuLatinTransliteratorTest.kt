package dev.sebesta.dastlauncher.data.search.normalize

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The platform's ICU transliteration, as the device would run it (Robolectric ships android.icu). */
@RunWith(RobolectricTestRunner::class)
class IcuLatinTransliteratorTest {
    private val transliterator = IcuLatinTransliterator.createOrNull()
    private val normalizer = TextNormalizer(transliterator)

    @Test
    fun `the transliterator is available`() {
        assertNotNull(transliterator)
    }

    @Test
    fun `a cyrillic name is found by latin text and by its own letters`() {
        val forms = normalizer.index("Телеграм").forms.map { it.compact }
        assertEquals("телеграм", forms.first())
        assertEquals("telegram", forms.last())
    }

    @Test
    fun `cyrillic ch becomes c with a caron and folds to c`() {
        assertEquals("cat", normalizer.index("Чат").forms.last().compact)
    }

    @Test
    fun `greek and japanese names get a latin reading`() {
        assertEquals(2, normalizer.index("Ελληνικά").forms.size)
        assertEquals("ellenika", normalizer.index("Ελληνικά").forms.last().compact)
        assertEquals("merukari", normalizer.index("メルカリ").forms.last().compact)
    }

    @Test
    fun `a latin name stays a single reading`() {
        assertEquals(1, normalizer.index("Chytrá domácnost").forms.size)
    }
}
