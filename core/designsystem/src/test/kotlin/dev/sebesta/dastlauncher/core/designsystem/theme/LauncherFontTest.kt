package dev.sebesta.dastlauncher.core.designsystem.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class LauncherFontTest {
    @Test
    fun everyFamilyIsFoundByItsKey() {
        LauncherFont.entries.forEach { font ->
            assertEquals(font, LauncherFont.fromKey(font.key))
        }
    }

    @Test
    fun theKeysTheStoresAndTheBackupFormatAlreadyUseStayTheSame() {
        assertEquals("bundled", LauncherFont.Allo.key)
        assertEquals("plus_jakarta_sans", LauncherFont.PlusJakartaSans.key)
        assertEquals("system", LauncherFont.System.key)
    }

    @Test
    fun aMissingOrUnknownKeyReadsAsTheBundledDefault() {
        assertEquals(LauncherFont.Allo, LauncherFont.fromKey(null))
        assertEquals(LauncherFont.Allo, LauncherFont.fromKey("family_from_a_later_version"))
    }
}
