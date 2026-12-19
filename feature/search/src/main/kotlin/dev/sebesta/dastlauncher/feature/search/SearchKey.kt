package dev.sebesta.dastlauncher.feature.search

import android.view.KeyEvent

object SearchKey {
    fun initialTextFor(event: KeyEvent): String? = initialTextFor(
        keyCode = event.keyCode,
        unicodeChar = event.unicodeChar,
        isCtrlPressed = event.isCtrlPressed,
        isAltPressed = event.isAltPressed,
    )

    fun initialTextFor(keyCode: Int, unicodeChar: Int, isCtrlPressed: Boolean, isAltPressed: Boolean): String? =
        when {
            isCtrlPressed && keyCode == KeyEvent.KEYCODE_F -> ""
            keyCode == KeyEvent.KEYCODE_SEARCH -> ""
            isCtrlPressed || isAltPressed -> null
            unicodeChar == 0 || Character.isISOControl(unicodeChar) -> null
            else -> String(Character.toChars(unicodeChar))
        }
}
