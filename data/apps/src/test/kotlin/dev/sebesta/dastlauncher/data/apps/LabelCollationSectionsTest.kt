package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppSection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Locale

/**
 * Sections and sort keys for a language list. Robolectric, because the collation is Android ICU, which the plain
 * unit-test android.jar only stubs.
 */
@RunWith(RobolectricTestRunner::class)
class LabelCollationSectionsTest {
    private val czech = LabelCollation(listOf(Locale.forLanguageTag("cs")))

    @Test
    fun `czech letters and the ch digraph file under their basic latin letter`() {
        assertEquals("A", czech.sortKey("Alpha").section)
        assertEquals("A", czech.sortKey("alpha").section)
        assertEquals("C", czech.sortKey("Cesta").section)
        assertEquals("C", czech.sortKey("Četa").section)
        assertEquals("H", czech.sortKey("Hora").section)
        assertEquals("C", czech.sortKey("Chata").section)
    }

    @Test
    fun `section order follows the language not code points`() {
        val order = listOf("Cesta", "Četa", "Chata", "Hora", "Zebra").map { czech.sortKey(it).sectionOrder }

        assertEquals(order.sorted(), order)
        // Cesta, Četa and Chata share the C section.
        assertEquals(3, order.toSet().size)
    }

    @Test
    fun `labels not starting with a letter go to the last section`() {
        for (label in listOf("1Password", "😀Chat", "_Alpha", " Alpha", "#tag")) {
            val key = czech.sortKey(label)
            assertEquals(label, AppSection.OTHER, key.section)
            assertEquals(label, Int.MAX_VALUE, key.sectionOrder)
        }
    }

    @Test
    fun `numbers inside a label compare by value`() {
        val two = czech.sortKey("App 2").collationKey
        val ten = czech.sortKey("App 10").collationKey

        assertTrue(two.compareTo(ten) < 0)
    }

    @Test
    fun `a label in an unlisted script is transliterated before filing`() {
        // Greek is not one of the listed languages, so the name files by its Latin reading.
        assertEquals("A", czech.sortKey("Αλφα").section)
        assertTrue(czech.normalizedKey("Αλφα").startsWith("a"))
    }

    @Test
    fun `without a transliterator an unlisted script goes to the last section`() {
        val noTransliterator = LabelCollation(listOf(Locale.forLanguageTag("cs")), toLatin = null)

        assertEquals(AppSection.OTHER, noTransliterator.sortKey("Αλφα").section)
        assertEquals("A", noTransliterator.sortKey("Alpha").section)
    }

    @Test
    fun `letters of the other listed languages file under their basic letter`() {
        val englishFirst = LabelCollation(listOf(Locale.ENGLISH, Locale.forLanguageTag("cs")))

        assertEquals("C", englishFirst.sortKey("Četa").section)
        assertEquals("A", englishFirst.sortKey("Alpha").section)
    }

    @Test
    fun `latin sections exist even when no listed language uses latin`() {
        val greek = LabelCollation(listOf(Locale.forLanguageTag("el")))

        assertEquals("A", greek.sortKey("Alpha").section)
    }

    @Test
    fun `an empty language list still files latin labels`() {
        val none = LabelCollation(emptyList())

        assertEquals("A", none.sortKey("Alpha").section)
        assertEquals(emptyList<Locale>(), none.locales)
    }

    @Test
    fun `the normalized key is the lowercased label and empty stays empty`() {
        assertEquals("", czech.normalizedKey(""))
        assertEquals("četa", czech.normalizedKey("ČETA"))
        assertEquals("alpha", czech.normalizedKey("Alpha"))
    }

    @Test
    fun `sort keys are cached per label`() {
        assertSame(czech.sortKey("Alpha"), czech.sortKey("Alpha"))
    }
}
