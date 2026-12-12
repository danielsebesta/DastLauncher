package dev.sebesta.dastlauncher.feature.home.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.text.Collator
import java.util.Locale

class AppSectioningTest {
    private val collator = Collator.getInstance(Locale.ENGLISH)

    private fun app(label: String) = HomeApp(AppKey("test.${label.lowercase()}", "Main", profileSerial = 0), label)

    @Test
    fun plainLettersKeepTheirLetterInUpperCase() {
        assertEquals("M", sectionKey("maps"))
        assertEquals("M", sectionKey("Maps"))
    }

    @Test
    fun accentsFoldToTheirLetter() {
        assertEquals("C", sectionKey("Čtečka"))
        assertEquals("Z", sectionKey("Žabka"))
    }

    @Test
    fun digitsSymbolsAndEmptyLabelsGoToTheSymbolsSection() {
        assertEquals(SYMBOLS_SECTION, sectionKey("1Password"))
        assertEquals(SYMBOLS_SECTION, sectionKey("@home"))
        assertEquals(SYMBOLS_SECTION, sectionKey("   "))
    }

    @Test
    fun leadingWhitespaceIsIgnored() {
        assertEquals("B", sectionKey("  Banka"))
    }

    @Test
    fun sectionsAreInAlphabeticalOrderWithSymbolsLast() {
        val sections = sectionApps(listOf(app("Zprávy"), app("1Password"), app("Alarm"), app("Čtečka")), collator)

        assertEquals(listOf("A", "C", "Z", SYMBOLS_SECTION), sections.map { it.key })
    }

    @Test
    fun appsInASectionAreSortedByLabel() {
        val sections = sectionApps(listOf(app("Maps"), app("Mail"), app("Music")), collator)

        assertEquals(listOf("Mail", "Maps", "Music"), sections.single().apps.map { it.label })
    }

    @Test
    fun noAppsMakeNoSections() {
        assertEquals(emptyList<AppSection>(), sectionApps(emptyList(), collator))
    }
}
