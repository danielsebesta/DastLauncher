package dev.sebesta.dastlauncher.core.ui.input

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.rightClick
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class InputModifiersTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var inputMode: InputModeManager? = null
    private var clicks = 0
    private var longPresses = 0

    private fun focus(node: SemanticsNodeInteraction) {
        composeRule.runOnUiThread { inputMode?.requestInputMode(InputMode.Keyboard) }
        node.performSemanticsAction(SemanticsActions.RequestFocus)
    }

    private fun contextMenuRow() {
        composeRule.setContent {
            inputMode = LocalInputModeManager.current
            Box(
                Modifier
                    .size(100.dp)
                    .testTag("row")
                    .onContextMenuKey { longPresses++ }
                    .clickable { clicks++ },
            )
        }
    }

    @Test
    fun shiftEnterRunsTheLongPressAndNotTheClick() {
        contextMenuRow()
        val row = composeRule.onNodeWithTag("row")
        focus(row)

        row.performKeyInput {
            keyDown(Key.ShiftLeft)
            keyDown(Key.Enter)
            keyUp(Key.Enter)
            keyUp(Key.ShiftLeft)
        }

        assertEquals(1, longPresses)
        assertEquals(0, clicks)
    }

    @Test
    fun plainEnterStillClicksAndRunsNoLongPress() {
        contextMenuRow()
        val row = composeRule.onNodeWithTag("row")
        focus(row)

        row.performKeyInput {
            keyDown(Key.Enter)
            keyUp(Key.Enter)
        }

        assertEquals(1, clicks)
        assertEquals(0, longPresses)
    }

    @Test
    fun theMenuKeyGamepadXAndShiftF10AllRunTheLongPress() {
        contextMenuRow()
        val row = composeRule.onNodeWithTag("row")
        focus(row)

        row.performKeyInput {
            keyDown(Key.Menu)
            keyUp(Key.Menu)
            keyDown(Key.ButtonX)
            keyUp(Key.ButtonX)
            keyDown(Key.ShiftLeft)
            keyDown(Key.F10)
            keyUp(Key.F10)
            keyUp(Key.ShiftLeft)
        }

        assertEquals(3, longPresses)
        assertEquals(0, clicks)
    }

    @Test
    fun aRightClickRunsTheSecondaryActionAndNotTheClick() {
        composeRule.setContent {
            Box(
                Modifier
                    .size(100.dp)
                    .testTag("row")
                    .onSecondaryClick { longPresses++ }
                    .clickable { clicks++ },
            )
        }

        composeRule.onNodeWithTag("row").performMouseInput { rightClick() }

        assertEquals(1, longPresses)
        assertEquals(0, clicks)
    }

    @Test
    fun aLeftClickStaysAClick() {
        composeRule.setContent {
            Box(
                Modifier
                    .size(100.dp)
                    .testTag("row")
                    .onSecondaryClick { longPresses++ }
                    .clickable { clicks++ },
            )
        }

        composeRule.onNodeWithTag("row").performMouseInput { click() }

        assertEquals(0, longPresses)
        assertEquals(1, clicks)
    }

    @Test
    fun theWheelReportsItsDirectionAndAConsumedWheelDoesNotReachOthers() {
        val deltas = mutableListOf<Float>()
        composeRule.setContent {
            Box(
                Modifier
                    .size(100.dp)
                    .testTag("surface")
                    .onWheelScroll { delta ->
                        deltas += delta
                        true
                    },
            )
        }

        composeRule.onNodeWithTag("surface").performMouseInput { scroll(delta = 3f) }
        composeRule.onNodeWithTag("surface").performMouseInput { scroll(delta = -2f) }

        assertEquals(2, deltas.size)
        assertEquals(true, deltas[0] > 0f)
        assertEquals(true, deltas[1] < 0f)
    }

    @Test
    fun pageKeysReachTheLauncherWhileARowHasFocus() {
        val sent = mutableListOf<LauncherKeyAction>()
        val host = LauncherKeyHost().apply { register { action -> sent.add(action) } }
        composeRule.setContent {
            inputMode = LocalInputModeManager.current
            Box(Modifier.sendsSectionKeys(host)) {
                Box(Modifier.size(100.dp).testTag("row").clickable { clicks++ })
            }
        }
        val row = composeRule.onNodeWithTag("row")
        focus(row)

        row.performKeyInput {
            keyDown(Key.PageDown)
            keyUp(Key.PageDown)
            keyDown(Key.PageUp)
            keyUp(Key.PageUp)
            keyDown(Key.Enter)
            keyUp(Key.Enter)
        }

        assertEquals(listOf(LauncherKeyAction.NextSection, LauncherKeyAction.PreviousSection), sent)
        assertEquals(1, clicks)
    }

    @Test
    fun pageKeysSwitchSectionsInsteadOfScrollingTheColumn() {
        val sent = mutableListOf<LauncherKeyAction>()
        val host = LauncherKeyHost().apply { register { action -> sent.add(action) } }
        val scroll = ScrollState(0)
        composeRule.setContent {
            inputMode = LocalInputModeManager.current
            Column(
                Modifier
                    .size(100.dp)
                    .sendsSectionKeysBeforeScrolling(host)
                    .verticalScroll(scroll),
            ) {
                Box(Modifier.size(100.dp).testTag("row").clickable { clicks++ })
                Box(Modifier.size(400.dp))
            }
        }
        val row = composeRule.onNodeWithTag("row")
        focus(row)

        row.performKeyInput {
            keyDown(Key.PageDown)
            keyUp(Key.PageDown)
        }

        assertEquals(listOf(LauncherKeyAction.NextSection), sent)
        assertEquals(0, scroll.value)
    }
}
