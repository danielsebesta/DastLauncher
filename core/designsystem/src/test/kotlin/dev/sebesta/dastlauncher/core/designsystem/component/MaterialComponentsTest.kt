package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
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
class MaterialComponentsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun timePickerConfirmHandsBackTheShownTime() {
        var confirmed: Pair<Int, Int>? = null
        composeRule.setContent {
            DastLauncherTheme {
                DastTimePickerDialog(
                    initialHour = 7,
                    initialMinute = 30,
                    onDismissRequest = {},
                    onConfirm = { hour, minute -> confirmed = hour to minute },
                    confirmLabel = "Set time",
                    dismissLabel = "Cancel",
                    is24Hour = true,
                )
            }
        }

        composeRule.onNodeWithText("Set time").assertIsEnabled().performClick()
        assertEquals(7 to 30, confirmed)
    }

    @Test
    fun snackbarHostShowsMessageAndAction() {
        composeRule.setContent {
            DastLauncherTheme {
                val hostState = remember { SnackbarHostState() }
                LaunchedEffect(hostState) {
                    hostState.showSnackbar(message = "App hidden", actionLabel = "Undo")
                }
                Box(Modifier.fillMaxSize()) {
                    DastSnackbarHost(hostState = hostState)
                }
            }
        }

        composeRule.onNodeWithText("App hidden").assertIsDisplayed()
        composeRule.onNodeWithText("Undo").assertIsDisplayed()
    }

    @Test
    fun emptySnackbarHostTakesNoRoom() {
        composeRule.setContent {
            DastLauncherTheme {
                DastSnackbarHost(hostState = remember { SnackbarHostState() }, modifier = Modifier.testTag("host"))
            }
        }

        composeRule.onNodeWithTag("host").assertHeightIsEqualTo(0.dp)
    }
}
