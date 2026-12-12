package dev.sebesta.dastlauncher.feature.search

import android.view.KeyEvent

/**
 * A hardware keyboard opens search from home (rule 1): a printable key opens it with that character already in the
 * field, and the Search key or Ctrl+F opens it empty. No other key opens search.
 */
object SearchKey {
    /** The text search opens with, or null when [event] is not a key that opens it. */
    fun initialTextFor(event: KeyEvent): String? = initialTextFor(
        keyCode = event.keyCode,
        unicodeChar = event.unicodeChar,
        isCtrlPressed = event.isCtrlPressed,
        isAltPressed = event.isAltPressed,
    )

    /** The rule itself, without a key event: nothing to open with, the character typed, or an empty text. */
    fun initialTextFor(keyCode: Int, unicodeChar: Int, isCtrlPressed: Boolean, isAltPressed: Boolean): String? =
        when {
            isCtrlPressed && keyCode == KeyEvent.KEYCODE_F -> ""

            keyCode == KeyEvent.KEYCODE_SEARCH -> ""

            // Ctrl and Alt combinations are commands, not text, and control characters are not text at all.
            isCtrlPressed || isAltPressed -> null

            unicodeChar == 0 || Character.isISOControl(unicodeChar) -> null

            else -> String(Character.toChars(unicodeChar))
        }
}
