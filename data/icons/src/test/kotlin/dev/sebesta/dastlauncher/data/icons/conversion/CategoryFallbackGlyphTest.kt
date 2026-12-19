package dev.sebesta.dastlauncher.data.icons.conversion

import android.content.pm.ApplicationInfo
import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryFallbackGlyphTest {
    @Test
    fun `every declared category maps to a bundled symbol`() {
        val expected = mapOf(
            ApplicationInfo.CATEGORY_GAME to "sports_esports",
            ApplicationInfo.CATEGORY_AUDIO to "music_note",
            ApplicationInfo.CATEGORY_VIDEO to "movie",
            ApplicationInfo.CATEGORY_IMAGE to "photo_library",
            ApplicationInfo.CATEGORY_SOCIAL to "chat",
            ApplicationInfo.CATEGORY_NEWS to "newspaper",
            ApplicationInfo.CATEGORY_MAPS to "map",
            ApplicationInfo.CATEGORY_PRODUCTIVITY to "checklist",
            ApplicationInfo.CATEGORY_ACCESSIBILITY to "shield",
        )
        for ((category, symbol) in expected) {
            val fallback = CategoryFallbackGlyph.forCategory(category, packageName = "com.example.app")
            assertEquals(CategoryFallbackGlyph.Symbol(symbol, category), fallback)
            assertTrue(MaterialSymbolCatalog.contains(symbol))
        }
    }

    @Test
    fun `undefined and unknown categories get the neutral ring`() {
        assertEquals(
            CategoryFallbackGlyph.NeutralRing,
            CategoryFallbackGlyph.forCategory(ApplicationInfo.CATEGORY_UNDEFINED),
        )
        assertEquals(CategoryFallbackGlyph.NeutralRing, CategoryFallbackGlyph.forCategory(null))
        assertEquals(CategoryFallbackGlyph.NeutralRing, CategoryFallbackGlyph.forCategory(999))
    }

    @Test
    fun `intent and known package refine the category as the symbols default does`() {
        // A calendar files itself under productivity; the intent glyph wins there.
        val calendar = CategoryFallbackGlyph.forCategory(
            ApplicationInfo.CATEGORY_PRODUCTIVITY,
            intentSymbol = "calendar_today",
            packageName = "com.example.calendar",
        )
        assertEquals(
            CategoryFallbackGlyph.Symbol("calendar_today", ApplicationInfo.CATEGORY_PRODUCTIVITY),
            calendar,
        )
        // Contacts keep their own icon under the symbols default, but a fallback still needs a glyph.
        val contacts = CategoryFallbackGlyph.forCategory(
            ApplicationInfo.CATEGORY_SOCIAL,
            packageName = "com.google.android.contacts",
        )
        assertEquals(
            CategoryFallbackGlyph.Symbol("chat", ApplicationInfo.CATEGORY_SOCIAL),
            contacts,
        )
    }
}
