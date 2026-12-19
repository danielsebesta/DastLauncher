package dev.sebesta.dastlauncher.core.ui.input

import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.nativeKeyCode
import android.view.KeyEvent as AndroidKeyEvent

object LauncherKeyMap {
    fun actionFor(keyCode: Int, shift: Boolean): LauncherKeyAction? = when (keyCode) {
        AndroidKeyEvent.KEYCODE_ESCAPE, AndroidKeyEvent.KEYCODE_BUTTON_B -> LauncherKeyAction.Dismiss

        AndroidKeyEvent.KEYCODE_MENU, AndroidKeyEvent.KEYCODE_BUTTON_X -> LauncherKeyAction.ContextMenu

        AndroidKeyEvent.KEYCODE_ENTER, AndroidKeyEvent.KEYCODE_NUMPAD_ENTER, AndroidKeyEvent.KEYCODE_F10 ->
            if (shift) LauncherKeyAction.ContextMenu else null

        AndroidKeyEvent.KEYCODE_BUTTON_START -> LauncherKeyAction.HomeMenu

        AndroidKeyEvent.KEYCODE_BUTTON_Y, AndroidKeyEvent.KEYCODE_BUTTON_SELECT -> LauncherKeyAction.Search

        AndroidKeyEvent.KEYCODE_BUTTON_L1, AndroidKeyEvent.KEYCODE_PAGE_UP -> LauncherKeyAction.PreviousSection

        AndroidKeyEvent.KEYCODE_BUTTON_R1, AndroidKeyEvent.KEYCODE_PAGE_DOWN -> LauncherKeyAction.NextSection

        AndroidKeyEvent.KEYCODE_MOVE_HOME -> LauncherKeyAction.FirstSection

        AndroidKeyEvent.KEYCODE_MOVE_END -> LauncherKeyAction.LastSection

        else -> null
    }

    fun actionFor(event: KeyEvent): LauncherKeyAction? = actionFor(event.key.nativeKeyCode, event.isShiftPressed)

    fun actionFor(event: AndroidKeyEvent): LauncherKeyAction? = actionFor(event.keyCode, event.isShiftPressed)
}
