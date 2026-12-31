package dev.sebesta.dastlauncher.core.designsystem.focus

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class KeepsFocusInsideTest {
    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var focus: FocusManager
    private lateinit var inputMode: InputModeManager

    @Before
    fun showAPopupBetweenTwoButtons() {
        composeRule.setContent {
            focus = LocalFocusManager.current
            inputMode = LocalInputModeManager.current
            DastLauncherTheme {
                Column {
                    Button(onClick = {}) { Text("Above") }
                    Column(Modifier.keepsFocusInside()) {
                        Button(onClick = {}) { Text("First") }
                        Button(onClick = {}) { Text("Last") }
                    }
                    Button(onClick = {}) { Text("Below") }
                }
            }
        }
        composeRule.runOnUiThread { inputMode.requestInputMode(InputMode.Keyboard) }
    }

    private fun focusOn(label: String) {
        composeRule.onNodeWithText(label).performSemanticsAction(SemanticsActions.RequestFocus)
        composeRule.onNodeWithText(label).assertIsFocused()
    }

    private fun move(direction: FocusDirection) {
        composeRule.runOnUiThread { focus.moveFocus(direction) }
        composeRule.waitForIdle()
    }

    @Test
    fun tabGoesFromTheLastControlBackToTheFirst() {
        focusOn("Last")
        move(FocusDirection.Next)

        composeRule.onNodeWithText("First").assertIsFocused()
    }

    @Test
    fun shiftTabStopsAtTheFirstControl() {
        focusOn("First")
        move(FocusDirection.Previous)

        composeRule.onNodeWithText("First").assertIsFocused()
    }

    @Test
    fun arrowsStopAtTheEdges() {
        focusOn("Last")
        move(FocusDirection.Down)
        composeRule.onNodeWithText("Last").assertIsFocused()

        focusOn("First")
        move(FocusDirection.Up)
        composeRule.onNodeWithText("First").assertIsFocused()
    }
}
