package dev.sebesta.dastlauncher.data.icons.symbols

import android.content.pm.ApplicationInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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

    @Test
    fun `calendar apps get the calendar glyph, not the productivity checklist`() {
        val productivity = ApplicationInfo.CATEGORY_PRODUCTIVITY
        assertEquals("calendar_today", MaterialSymbolCategoryDefaults.symbolFor(productivity, null, CALENDAR))
        assertEquals("calendar_today", MaterialSymbolCategoryDefaults.symbolFor(null, null, "com.android.calendar"))
    }

    @Test
    fun `a generic calendar app is recognised by its intent over the productivity category`() {
        assertEquals(
            "calendar_today",
            MaterialSymbolCategoryDefaults.symbolFor(
                ApplicationInfo.CATEGORY_PRODUCTIVITY,
                "calendar_today",
                "org.example.planner",
            ),
        )
    }

    @Test
    fun `a productivity app with no standard intent still gets the checklist`() {
        assertEquals(
            "checklist",
            MaterialSymbolCategoryDefaults.symbolFor(ApplicationInfo.CATEGORY_PRODUCTIVITY, null, "org.example.todo"),
        )
    }

    @Test
    fun `files settings camera clock and calculator packages map to their own glyphs`() {
        val expected = mapOf(
            "com.google.android.apps.nbu.files" to "folder",
            "com.android.documentsui" to "folder",
            "com.android.settings" to "settings",
            "com.android.camera2" to "photo_camera",
            "com.google.android.deskclock" to "schedule",
            "com.google.android.calculator" to "calculate",
        )
        expected.forEach { (packageName, symbol) ->
            assertEquals(
                packageName,
                symbol,
                MaterialSymbolCategoryDefaults.symbolFor(ApplicationInfo.CATEGORY_PRODUCTIVITY, null, packageName),
            )
        }
    }

    @Test
    fun `every curated glyph exists in the bundled catalog`() {
        listOf("calendar_today", "folder", "settings", "photo_camera", "schedule", "calculate").forEach { name ->
            assertTrue(name, MaterialSymbolCatalog.contains(name))
        }
    }

    private companion object {
        const val CALENDAR = "com.google.android.calendar"
    }
}
