package dev.sebesta.dastlauncher.feature.settings.whatsnew

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class ChangelogLocalesTest {
    private val available = listOf("cs-CZ", "de-DE", "en-US", "he-IL", "pt-BR", "pt-PT")

    @Test
    fun theAppLanguageComesFirstAndEnglishLast() {
        assertEquals(listOf("cs-CZ", "en-US"), order("cs"))
        assertEquals(listOf("cs-CZ", "en-US"), order("cs-CZ"))
    }

    @Test
    fun theExactRegionWinsOverTheLanguage() {
        assertEquals(listOf("pt-PT", "pt-BR", "en-US"), order("pt-PT"))
    }

    @Test
    fun aMissingLanguageFallsBackToEnglish() {
        assertEquals(listOf("en-US"), order("fi-FI"))
        assertEquals(listOf("en-US"), order("en-GB", "de-DE"))
        assertEquals(listOf("en-US"), order())
    }

    @Test
    fun theNextPreferredLanguageIsTriedBeforeEnglish() {
        assertEquals(listOf("de-DE", "en-US"), order("fi-FI", "de-AT"))
    }

    @Test
    fun theOldHebrewCodeMatchesTheNewOne() {
        assertEquals(listOf("he-IL", "en-US"), order("iw-IL"))
    }

    private fun order(vararg tags: String): List<String> =
        ChangelogLocales.order(available, tags.map(Locale::forLanguageTag))
}
