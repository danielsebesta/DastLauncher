package dev.sebesta.dastlauncher.core.ui.input

import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The key map of accessibility-input spec rule 2: every key and gamepad button, and the keys it must leave alone. */
class LauncherKeyMapTest {
    private fun action(keyCode: Int, shift: Boolean = false) = LauncherKeyMap.actionFor(keyCode, shift)

    @Test
    fun escapeAndGamepadBDismiss() {
        assertEquals(LauncherKeyAction.Dismiss, action(KeyEvent.KEYCODE_ESCAPE))
        assertEquals(LauncherKeyAction.Dismiss, action(KeyEvent.KEYCODE_BUTTON_B))
    }

    @Test
    fun theLongPressEquivalentsAreShiftEnterShiftF10MenuAndGamepadX() {
        assertEquals(LauncherKeyAction.ContextMenu, action(KeyEvent.KEYCODE_ENTER, shift = true))
        assertEquals(LauncherKeyAction.ContextMenu, action(KeyEvent.KEYCODE_NUMPAD_ENTER, shift = true))
        assertEquals(LauncherKeyAction.ContextMenu, action(KeyEvent.KEYCODE_F10, shift = true))
        assertEquals(LauncherKeyAction.ContextMenu, action(KeyEvent.KEYCODE_MENU))
        assertEquals(LauncherKeyAction.ContextMenu, action(KeyEvent.KEYCODE_BUTTON_X))
    }

    @Test
    fun plainEnterAndF10AreLeftToActivation() {
        assertNull(action(KeyEvent.KEYCODE_ENTER))
        assertNull(action(KeyEvent.KEYCODE_NUMPAD_ENTER))
        assertNull(action(KeyEvent.KEYCODE_F10))
    }

    @Test
    fun startOpensTheHomeMenuAndYAndSelectOpenSearch() {
        assertEquals(LauncherKeyAction.HomeMenu, action(KeyEvent.KEYCODE_BUTTON_START))
        assertEquals(LauncherKeyAction.Search, action(KeyEvent.KEYCODE_BUTTON_Y))
        assertEquals(LauncherKeyAction.Search, action(KeyEvent.KEYCODE_BUTTON_SELECT))
    }

    @Test
    fun theShouldersAndThePageKeysStepSections() {
        assertEquals(LauncherKeyAction.PreviousSection, action(KeyEvent.KEYCODE_BUTTON_L1))
        assertEquals(LauncherKeyAction.PreviousSection, action(KeyEvent.KEYCODE_PAGE_UP))
        assertEquals(LauncherKeyAction.NextSection, action(KeyEvent.KEYCODE_BUTTON_R1))
        assertEquals(LauncherKeyAction.NextSection, action(KeyEvent.KEYCODE_PAGE_DOWN))
    }

    @Test
    fun homeAndEndGoToTheEndsOfTheList() {
        assertEquals(LauncherKeyAction.FirstSection, action(KeyEvent.KEYCODE_MOVE_HOME))
        assertEquals(LauncherKeyAction.LastSection, action(KeyEvent.KEYCODE_MOVE_END))
    }

    @Test
    fun focusMovementAndActivationKeysAreNotTheLaunchersToMap() {
        listOf(
            KeyEvent.KEYCODE_TAB,
            KeyEvent.KEYCODE_DPAD_UP,
            KeyEvent.KEYCODE_DPAD_DOWN,
            KeyEvent.KEYCODE_DPAD_CENTER,
            KeyEvent.KEYCODE_BUTTON_A,
            KeyEvent.KEYCODE_SPACE,
            KeyEvent.KEYCODE_A,
        ).forEach { assertNull("keyCode $it", action(it)) }
    }
}
