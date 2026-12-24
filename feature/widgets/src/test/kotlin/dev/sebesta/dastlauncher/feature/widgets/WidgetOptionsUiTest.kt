package dev.sebesta.dastlauncher.feature.widgets

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.height
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.widgets.ui.WidgetOptionsContent
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h720dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WidgetOptionsUiTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `options offer settings, full width, move, resize, reconfigure, add another, replace and remove`() {
        val events = mutableListOf<WidgetsEvent>()
        compose.setContent {
            DastLauncherTheme {
                WidgetOptionsContent(
                    state = WidgetOptionsState(
                        uuid = "w1",
                        label = "Weather",
                        canResize = true,
                        canReconfigure = true,
                        canOpenSettings = true,
                        fullWidth = false,
                        canMoveUp = true,
                        canMoveDown = true,
                    ),
                    onEvent = { events += it },
                )
            }
        }

        compose.onNodeWithText("Widget settings").assertIsDisplayed().performClick()
        compose.onNodeWithText("Replace clock").assertIsDisplayed().performClick()
        compose.onNodeWithText("Fill screen").assertIsDisplayed().assertIsOff().performClick()
        compose.onNodeWithText("Full width").assertIsDisplayed().assertIsOff().performClick()
        compose.onNodeWithText("Move").assertIsDisplayed()
        compose.onNodeWithContentDescription("Move up").assertIsEnabled().performClick()
        compose.onNodeWithContentDescription("Move down").assertIsEnabled().performClick()
        compose.onNodeWithText("Resize").assertIsDisplayed().performClick()
        compose.onNodeWithText("Configure").assertIsDisplayed().performClick()
        compose.onNodeWithText("Add another widget").assertIsDisplayed().performClick()
        compose.onNodeWithText("Replace widget").assertIsDisplayed().performClick()
        compose.onNodeWithText("Remove").assertIsDisplayed().performClick()

        assertEquals(
            listOf(
                WidgetsEvent.SettingsRequested,
                WidgetsEvent.ReplacesClockChanged(true),
                WidgetsEvent.FillsScreenChanged(true),
                WidgetsEvent.FullWidthChanged(true),
                WidgetsEvent.MoveUpRequested,
                WidgetsEvent.MoveDownRequested,
                WidgetsEvent.ResizeRequested,
                WidgetsEvent.ReconfigureRequested,
                WidgetsEvent.AddAnotherRequested,
                WidgetsEvent.ReplaceRequested,
                WidgetsEvent.RemoveRequested,
            ),
            events,
        )
    }

    @Test
    fun `options hide settings, reconfigure and move when unsupported or single`() {
        compose.setContent {
            DastLauncherTheme {
                WidgetOptionsContent(
                    state = WidgetOptionsState(
                        uuid = "w1",
                        label = "Clock",
                        canResize = false,
                        canReconfigure = false,
                        canOpenSettings = false,
                        fullWidth = true,
                        fillsScreen = true,
                        canMoveUp = false,
                        canMoveDown = false,
                    ),
                    onEvent = {},
                )
            }
        }

        compose.onNodeWithText("Fixed height").assertIsDisplayed()
        compose.onNodeWithText("Replace clock").assertIsDisplayed()
        compose.onNodeWithText("Fill screen").assertIsDisplayed().assertIsOn()
        compose.onNodeWithText("Full width").assertIsDisplayed().assertIsOn()
        compose.onNodeWithText("Widget settings").assertDoesNotExist()
        compose.onNodeWithText("Move").assertDoesNotExist()
        compose.onNodeWithText("Resize").assertDoesNotExist()
        compose.onNodeWithText("Configure").assertDoesNotExist()
        compose.onNodeWithText("Add another widget").assertIsDisplayed()
        compose.onNodeWithText("Replace widget").assertIsDisplayed()
        compose.onNodeWithText("Remove").assertIsDisplayed()
    }

    @Test
    fun `move disables up at top and down at bottom`() {
        compose.setContent {
            DastLauncherTheme {
                WidgetOptionsContent(
                    state = WidgetOptionsState(
                        uuid = "w1",
                        label = "Weather",
                        canMoveUp = false,
                        canMoveDown = true,
                    ),
                    onEvent = {},
                )
            }
        }

        compose.onNodeWithContentDescription("Move up").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Move down").assertIsEnabled()
    }
}
