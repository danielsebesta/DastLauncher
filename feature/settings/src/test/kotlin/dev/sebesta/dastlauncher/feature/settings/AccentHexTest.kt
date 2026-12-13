package dev.sebesta.dastlauncher.feature.settings

import dev.sebesta.dastlauncher.feature.settings.ui.AccentHex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AccentHexTest {
    @Test
    fun sixDigitsNameAnOpaqueColour() {
        assertEquals(0xFF1E88E5.toInt(), AccentHex.parse("1E88E5"))
    }

    @Test
    fun aLeadingHashAndLowerCaseAreAccepted() {
        assertEquals(0xFF1E88E5.toInt(), AccentHex.parse(" #1e88e5 "))
    }

    @Test
    fun tooFewDigitsAndNonDigitsAreRefused() {
        assertNull(AccentHex.parse("12345"))
        assertNull(AccentHex.parse("zzzzzz"))
        assertNull(AccentHex.parse("1E88E5FF"))
        assertNull(AccentHex.parse(""))
    }

    @Test
    fun aColourIsWrittenAsSixCapitalDigits() {
        assertEquals("1E88E5", AccentHex.format(0xFF1E88E5.toInt()))
        assertEquals("00000A", AccentHex.format(0xFF00000A.toInt()))
    }
}
