package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import org.junit.Assert.assertTrue
import org.junit.Test

internal class GestureDemoTest : SettingsScreenTestBase() {
    @Test
    fun swipingTheTestAreaUsesTheAssignedActionWithoutExecutingIt() {
        val bindings = GestureBindings(swipeUp = GestureAction.Nothing)
        show(SettingsPreviewData.gestures.copy(gestures = bindings))
        composeRule.onNodeWithText("Try a gesture").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("Gesture practice area").performTouchInput {
            swipe(Offset(centerX, height * 0.6f), Offset(centerX, height * 0.1f))
        }
        composeRule.onNodeWithText("No action assigned").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Try the Home button").performScrollTo().performClick()
        composeRule.onNodeWithText("Assigned action:", substring = true).assertExists()
        assertTrue(events.isEmpty())
    }

    @Test
    fun buttonDemoWorksEvenWithTheButtonHiddenOnHome() {
        val page = SettingsPreviewData.dastButton
        val button = page.home.dastButton.copy(enabled = false, tap = DastButtonAction.Nothing)
        show(page.copy(home = page.home.copy(dastButton = button)))
        composeRule.onNodeWithText("Try the Dast Button").performScrollTo().performClick()
        val sample = composeRule.onNodeWithContentDescription("Try the Dast Button")
        sample.performClick()
        composeRule.onNodeWithText("No action assigned").assertExists()
        sample.performTouchInput { swipe(bottomCenter, Offset(centerX, -height.toFloat())) }
        composeRule.onNodeWithText("Assigned action:", substring = true).assertExists()
        assertTrue(events.isEmpty())
    }
}
