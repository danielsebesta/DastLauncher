package dev.sebesta.dastlauncher.data.icons.symbols

import android.content.pm.ApplicationInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MaterialSymbolCategoryDefaultsTest {
    @Test
    fun `category precedes standard intent family`() {
        assertEquals(
            "sports_esports",
            MaterialSymbolCategoryDefaults.symbolFor(ApplicationInfo.CATEGORY_GAME, "phone", "com.example.game"),
        )
        assertEquals("phone", MaterialSymbolCategoryDefaults.symbolFor(null, "phone", "com.example.unknown"))
    }

    @Test
    fun `a well-known package beats a wrong store category`() {
        assertEquals(
            "public",
            MaterialSymbolCategoryDefaults.symbolFor(ApplicationInfo.CATEGORY_PRODUCTIVITY, null, "com.android.chrome"),
        )
    }

    @Test
    fun `contacts apps keep their own icon instead of a phone glyph`() {
        assertNull(MaterialSymbolCategoryDefaults.symbolFor(null, "phone", "com.google.android.contacts"))
        assertNull(MaterialSymbolCategoryDefaults.symbolFor(null, "phone", "com.android.contacts"))
    }

    @Test
    fun `well-known dialer packages suggest phone`() {
        assertEquals("phone", MaterialSymbolCategoryDefaults.symbolFor(null, "com.google.android.dialer"))
    }

    @Test
    fun `game category suggests esports`() {
        assertEquals(
            "sports_esports",
            MaterialSymbolCategoryDefaults.symbolFor(ApplicationInfo.CATEGORY_GAME, "com.example.game"),
        )
    }

    @Test
    fun `unknown apps have no default`() {
        assertNull(MaterialSymbolCategoryDefaults.symbolFor(ApplicationInfo.CATEGORY_UNDEFINED, "com.example.unknown"))
    }
}
