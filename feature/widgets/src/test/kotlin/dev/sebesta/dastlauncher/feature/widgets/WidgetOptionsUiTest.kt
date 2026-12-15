package dev.sebesta.dastlauncher.feature.widgets

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightBounds
import dev.sebesta.dastlauncher.feature.widgets.ui.WidgetOptionsContent
import dev.sebesta.dastlauncher.feature.widgets.ui.WidgetResizeFrame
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
        compose.onNodeWithText("Reconfigure").assertIsDisplayed().performClick()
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
        compose.onNodeWithText("Reconfigure").assertDoesNotExist()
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

    @Test
    fun `the resize steppers change the height in steps and report the settled height`() {
        val heights = mutableListOf<Int>()
        var done = false
        compose.setContent {
            DastLauncherTheme {
                WidgetResizeFrame(
                    currentHeightDp = CURRENT_DP,
                    bounds = WidgetHeightBounds(minDp = MIN_DP, maxDp = MAX_DP),
                    onHeightChange = { heights += it },
                    onDone = { done = true },
                ) { heightDp ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(heightDp.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    )
                }
            }
        }

        compose.onNodeWithContentDescription("Increase height").performClick()
        compose.onNodeWithContentDescription("Decrease height").performClick()
        assertEquals(listOf(CURRENT_DP + STEP_DP, CURRENT_DP), heights)

        compose.onNodeWithText("Done").performClick()
        assertEquals(true, done)
    }

    @Test
    fun `a stepper is named by its action and its bare glyph is not read`() {
        compose.setContent {
            DastLauncherTheme {
                WidgetResizeFrame(
                    currentHeightDp = CURRENT_DP,
                    bounds = WidgetHeightBounds(minDp = MIN_DP, maxDp = MAX_DP),
                    onHeightChange = {},
                    onDone = {},
                ) { heightDp -> Box(Modifier.height(heightDp.dp)) }
            }
        }

        compose.onNodeWithContentDescription("Increase height").assertIsDisplayed()
        compose.onNodeWithText("+").assertDoesNotExist()
        compose.onNodeWithText("-").assertDoesNotExist()
    }

    @Test
    fun `the decrease stepper does nothing at the minimum height`() {
        val heights = mutableListOf<Int>()
        compose.setContent {
            DastLauncherTheme {
                WidgetResizeFrame(
                    currentHeightDp = MIN_DP,
                    bounds = WidgetHeightBounds(minDp = MIN_DP, maxDp = MAX_DP),
                    onHeightChange = { heights += it },
                    onDone = {},
                ) { heightDp ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(heightDp.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    )
                }
            }
        }

        compose.onNodeWithContentDescription("Decrease height").assertIsNotEnabled()

        assertEquals(emptyList<Int>(), heights)
    }

    private companion object {
        const val MIN_DP = 64
        const val MAX_DP = 200
        const val CURRENT_DP = 120
        const val STEP_DP = 16
    }
}
