package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The alphabet rail from a keyboard or a gamepad (accessibility-input spec rule 7) and its adjustable semantics. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class AlphabetRailKeysTest {
    @get:Rule
    val compose = createComposeRule()

    private val jumps = mutableListOf<Int>()
    private var inputMode: InputModeManager? = null

    private fun showFocusedAt(committed: Int) {
        compose.setContent {
            inputMode = LocalInputModeManager.current
            DastLauncherTheme {
                val preview = rememberRailPreviewState()
                Box(Modifier.fillMaxSize()) {
                    AlphabetRail(
                        entries = preview.entries,
                        layout = preview.layout,
                        controller = preview.controller,
                        committedEntry = committed,
                        onJump = { jumps += it },
                    )
                }
            }
        }
        compose.runOnUiThread { inputMode?.requestInputMode(InputMode.Keyboard) }
        compose.onNodeWithTag(HomeTestTags.RAIL).performSemanticsAction(SemanticsActions.RequestFocus)
    }

    private fun press(keys: List<Key>) {
        compose.onNodeWithTag(HomeTestTags.RAIL).performKeyInput {
            keys.forEach {
                keyDown(it)
                keyUp(it)
            }
        }
    }

    @Test
    fun theGamepadShouldersStepOneEntryBackAndOn() {
        showFocusedAt(committed = 4)

        press(listOf(Key.ButtonR1, Key.ButtonL1))

        assertEquals(listOf(5, 3), jumps)
    }

    @Test
    fun theArrowsPagesAndEndsMoveTheRail() {
        showFocusedAt(committed = 6)

        press(listOf(Key.DirectionUp, Key.DirectionDown, Key.PageDown, Key.PageUp, Key.MoveHome))

        assertEquals(listOf(5, 7, 11, 1, 0), jumps)
    }

    @Test
    fun theRailIsAnAdjustableControlWithAStateAndActions() {
        showFocusedAt(committed = 2)

        val config = compose.onNodeWithTag(HomeTestTags.RAIL).fetchSemanticsNode().config
        assertTrue(SemanticsProperties.ProgressBarRangeInfo in config)
        assertTrue(SemanticsActions.SetProgress in config)
        assertTrue(config[SemanticsActions.CustomActions].size >= 4)
    }
}
