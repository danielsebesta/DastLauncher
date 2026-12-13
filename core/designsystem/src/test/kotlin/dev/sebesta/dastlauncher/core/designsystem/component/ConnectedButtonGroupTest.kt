package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.testing.assertHasRole
import dev.sebesta.dastlauncher.core.testing.assertMinTouchTargetHeight
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class ConnectedButtonGroupTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun exposesSelectedSemanticsRoleAndMinimumHeight() {
        var selected by mutableStateOf("Left")
        composeRule.setContent {
            DastLauncherTheme {
                ConnectedButtonGroup(
                    options = listOf("Left", "Auto", "Right"),
                    selected = selected,
                    onSelect = { selected = it },
                    label = { it },
                )
            }
        }

        composeRule.onNodeWithText("Left")
            .assertIsSelected()
            .assertHasRole(Role.RadioButton)
            .assertMinTouchTargetHeight(Sizes.ConnectedButtonMinHeight)
        composeRule.onNodeWithText("Auto").assertIsNotSelected()
        composeRule.onNodeWithText("Right").assertIsNotSelected()

        composeRule.onNodeWithText("Right").performClick()
        assertEquals("Right", selected)
        composeRule.onNodeWithText("Right").assertIsSelected()
        composeRule.onNodeWithText("Left").assertIsNotSelected()
    }

    @Test
    fun passesActiveStateToIconSlotAndHonoursDisabledState() {
        var clicks = 0
        composeRule.setContent {
            DastLauncherTheme {
                ConnectedButtonGroup(
                    options = listOf("One", "Two"),
                    selected = "One",
                    onSelect = { clicks++ },
                    label = { it },
                    icon = { option, isSelected ->
                        Box(Modifier.testTag("icon-$option-$isSelected"))
                    },
                    enabled = false,
                )
            }
        }

        composeRule.onNodeWithTag("icon-One-true", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("icon-Two-false", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("Two").performClick()
        assertEquals(0, clicks)
    }
}
