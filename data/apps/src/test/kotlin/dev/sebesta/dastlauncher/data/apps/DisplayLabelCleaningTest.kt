package dev.sebesta.dastlauncher.data.apps

import org.junit.Assert.assertEquals
import org.junit.Test

class DisplayLabelCleaningTest {
    @Test
    fun `line breaks of every kind become spaces`() {
        assertEquals("Alpha Bravo", displayLabel("Alpha\nBravo", "example.alpha"))
        assertEquals("Alpha Bravo", displayLabel("Alpha\r\nBravo", "example.alpha"))
        assertEquals("Alpha Bravo", displayLabel("Alpha\u2028Bravo", "example.alpha"))
        assertEquals("Alpha Bravo", displayLabel("Alpha\u2029Bravo", "example.alpha"))
        assertEquals("Alpha Bravo", displayLabel("Alpha\u0085Bravo", "example.alpha"))
    }

    @Test
    fun `invisible formatting characters are dropped`() {
        assertEquals("Alpha", displayLabel("Al\u200Bpha", "example.alpha"))
        assertEquals("Alpha", displayLabel("\u200EAlpha\u200F", "example.alpha"))
        assertEquals("Alpha", displayLabel("\uFEFFAlpha", "example.alpha"))
    }

    @Test
    fun `the label is trimmed and a blank label falls back to a name read from the package`() {
        assertEquals("Alpha", displayLabel("  Alpha  ", "example.alpha"))
        assertEquals("Example", displayLabel("", "example.alpha"))
        assertEquals("Example", displayLabel(" \n ", "example.alpha"))
        assertEquals("Example", displayLabel("\u200B\u200E", "example.alpha"))
    }

    @Test
    fun `ordinary labels pass through unchanged including diacritics`() {
        assertEquals("Česká pošta", displayLabel("Česká pošta", "example.post"))
        assertEquals("1Password", displayLabel("1Password", "example.one"))
    }
}
