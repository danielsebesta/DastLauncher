package dev.sebesta.dastlauncher.data.icons.symbols

import android.content.pm.ApplicationInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MaterialSymbolCategoryDefaultsTest {
    @Test
    fun `category precedes standard intent family and package mapping`() {
        assertEquals(
            "sports_esports",
            MaterialSymbolCategoryDefaults.symbolFor(
                ApplicationInfo.CATEGORY_GAME,
                "phone",
                "com.google.android.dialer",
            ),
        )
        assertEquals("phone", MaterialSymbolCategoryDefaults.symbolFor(null, "phone", "com.example.unknown"))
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
