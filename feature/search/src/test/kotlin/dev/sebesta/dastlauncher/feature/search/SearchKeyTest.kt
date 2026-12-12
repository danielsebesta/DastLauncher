package dev.sebesta.dastlauncher.feature.search

import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Rule 1: which hardware keys open search from home, and with what the field opens. */
class SearchKeyTest {
    private fun key(keyCode: Int, unicodeChar: Int = 0, ctrl: Boolean = false, alt: Boolean = false) =
        SearchKey.initialTextFor(keyCode, unicodeChar, ctrl, alt)

    @Test
    fun `a printable key opens search with its character`() {
        assertEquals("c", key(KeyEvent.KEYCODE_C, 'c'.code))
        assertEquals("C", key(KeyEvent.KEYCODE_C, 'C'.code))
        assertEquals("7", key(KeyEvent.KEYCODE_7, '7'.code))
    }

    @Test
    fun `a letter outside the Latin alphabet keeps its character`() {
        assertEquals("č", key(KeyEvent.KEYCODE_C, 'č'.code))
        assertEquals("щ", key(KeyEvent.KEYCODE_UNKNOWN, 'щ'.code))
    }

    @Test
    fun `the Search key opens search empty`() {
        assertEquals("", key(KeyEvent.KEYCODE_SEARCH))
    }

    @Test
    fun `Ctrl+F opens search empty`() {
        assertEquals("", key(KeyEvent.KEYCODE_F, 'f'.code, ctrl = true))
    }

    @Test
    fun `Ctrl with another letter is a command, not a search`() {
        assertNull(key(KeyEvent.KEYCODE_A, 'a'.code, ctrl = true))
        assertNull(key(KeyEvent.KEYCODE_V, 'v'.code, ctrl = true))
    }

    @Test
    fun `Alt combinations are commands too`() {
        assertNull(key(KeyEvent.KEYCODE_TAB, 0, alt = true))
    }

    @Test
    fun `keys without a character open nothing`() {
        assertNull(key(KeyEvent.KEYCODE_BACK))
        assertNull(key(KeyEvent.KEYCODE_DPAD_DOWN))
        assertNull(key(KeyEvent.KEYCODE_VOLUME_UP))
        assertNull(key(KeyEvent.KEYCODE_SHIFT_LEFT))
    }

    @Test
    fun `control characters are not text to search for`() {
        assertNull(key(KeyEvent.KEYCODE_ENTER, '\n'.code))
        assertNull(key(KeyEvent.KEYCODE_TAB, '\t'.code))
    }
}
