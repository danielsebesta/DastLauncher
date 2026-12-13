package dev.sebesta.dastlauncher.feature.widgets

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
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
    fun `options offer resize and reconfigure when the provider supports them`() {
        var resizes = 0
        var reconfigures = 0
        compose.setContent {
            DastLauncherTheme {
                WidgetOptionsContent(
                    label = "Weather",
                    canResize = true,
                    canReconfigure = true,
                    onResize = { resizes++ },
                    onReconfigure = { reconfigures++ },
                    onReplace = {},
                    onRemove = {},
                )
            }
        }

        compose.onNodeWithText("Resize").assertIsDisplayed().performClick()
        compose.onNodeWithText("Reconfigure").assertIsDisplayed().performClick()
        compose.onNodeWithText("Replace widget").assertIsDisplayed()
        compose.onNodeWithText("Remove").assertIsDisplayed()
        assertEquals(1, resizes)
        assertEquals(1, reconfigures)
    }

    @Test
    fun `options show fixed height and no reconfigure for a provider without them`() {
        compose.setContent {
            DastLauncherTheme {
                WidgetOptionsContent(
                    label = "Clock",
                    canResize = false,
                    canReconfigure = false,
                    onResize = {},
                    onReconfigure = {},
                    onReplace = {},
                    onRemove = {},
                )
            }
        }

        compose.onNodeWithText("Fixed height").assertIsDisplayed()
        compose.onNodeWithText("Resize").assertDoesNotExist()
        compose.onNodeWithText("Reconfigure").assertDoesNotExist()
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

        compose.onNodeWithText("+").performClick()
        compose.onNodeWithText("-").performClick()
        assertEquals(listOf(CURRENT_DP + STEP_DP, CURRENT_DP), heights)

        compose.onNodeWithText("Done").performClick()
        assertEquals(true, done)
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

        compose.onNodeWithText("-").assertIsNotEnabled()

        assertEquals(emptyList<Int>(), heights)
    }

    private companion object {
        const val MIN_DP = 64
        const val MAX_DP = 200
        const val CURRENT_DP = 120
        const val STEP_DP = 16
    }
}
