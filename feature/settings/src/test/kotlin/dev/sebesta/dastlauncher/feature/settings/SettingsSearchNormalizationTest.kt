package dev.sebesta.dastlauncher.feature.settings

import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import dev.sebesta.dastlauncher.feature.settings.search.SettingsSearch
import dev.sebesta.dastlauncher.feature.settings.search.SettingsStrings
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsSearchNormalizationTest {
    @Test
    fun `search preserves Devanagari vowel signs and kana dakuten`() {
        assertTrue(SettingsSearch.search("हिन्दी", strings("हिन्दी")).isNotEmpty())
        assertTrue(SettingsSearch.search("ば", strings("ば")).isNotEmpty())
        assertFalse(SettingsSearch.search("は", strings("ば")).isNotEmpty())
    }

    private fun strings(value: String) = SettingsStrings { id ->
        if (SearchableSetting.entries.any { it.title == id }) listOf(value) else emptyList()
    }
}
