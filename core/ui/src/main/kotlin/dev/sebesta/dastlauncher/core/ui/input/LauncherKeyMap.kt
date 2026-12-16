package dev.sebesta.dastlauncher.core.ui.input

import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.nativeKeyCode
import android.view.KeyEvent as AndroidKeyEvent

/**
 * The one key map of the launcher (accessibility-input spec, rule 2): the Android key codes of a hardware keyboard, a
 * D-pad remote and a gamepad, and the [LauncherKeyAction] each stands for. Focus movement (Tab, the arrows, the D-pad)
 * and activation (Enter, Space, D-pad centre, gamepad A) belong to Compose and are not listed here.
 */
object LauncherKeyMap {
    /** The action [keyCode] stands for with Shift [shift] held, or null when it is not one of the launcher's keys. */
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

    /** The action a Compose key event stands for, or null. */
    fun actionFor(event: KeyEvent): LauncherKeyAction? = actionFor(event.key.nativeKeyCode, event.isShiftPressed)

    /** The action a platform key event stands for, or null; the activity uses it for keys Compose left unhandled. */
    fun actionFor(event: AndroidKeyEvent): LauncherKeyAction? = actionFor(event.keyCode, event.isShiftPressed)
}
