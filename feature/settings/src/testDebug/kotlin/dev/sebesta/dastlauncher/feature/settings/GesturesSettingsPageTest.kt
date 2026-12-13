package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

internal class GesturesSettingsPageTest : SettingsScreenTestBase() {
    @Test
    fun choosingLockScreenStoresItAndOpensTheDisclosure() {
        show(SettingsPreviewData.gestures)
        composeRule.onNodeWithText("Swipe up on home").performClick()
        composeRule.onAllNodesWithText("Needs lock service", substring = true).onFirst()
            .performScrollTo().performClick()

        assertEquals(
            SettingsEvent.GestureActionSelected(ConfigurableGesture.SwipeUp, GestureAction.LockScreen),
            events.single(),
        )
        composeRule.onNodeWithText("Allow DastLauncher to lock the screen?").assertIsDisplayed()

        composeRule.onNodeWithText("Continue").performClick()
        assertEquals(SettingsEvent.OpenAccessibilitySettingsRequested, events.last())
    }

    @Test
    fun choosingAnAppStoresItsPackage() {
        show(SettingsPreviewData.gestures)
        composeRule.onNodeWithText("Double-tap on empty space").performClick()
        composeRule.onNodeWithText("Open an app").performScrollTo().performClick()
        composeRule.onAllNodesWithText("Maps").onFirst().performScrollTo().performClick()

        assertEquals(
            SettingsEvent.GestureActionSelected(
                ConfigurableGesture.DoubleTap,
                GestureAction.OpenApp("com.example.maps", "com.example.maps.Main", BoundAppProfile.Personal),
            ),
            events.single(),
        )
    }

    @Test
    fun theLockServiceRowTurnsOnThroughTheDisclosure() {
        show(SettingsPreviewData.gestures)
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Off"))
        composeRule.onNodeWithText("Off").assertIsDisplayed()
        composeRule.onNodeWithText("Turn on").performClick()

        composeRule.onNodeWithText("Allow DastLauncher to lock the screen?").assertIsDisplayed()
        assertTrue(events.isEmpty())
    }

    @Test
    fun rowSwipesOfferOnlyRowActions() {
        show(SettingsPreviewData.gestures)
        composeRule.onNode(hasScrollToNodeAction())
            .performScrollToNode(hasText("Swipe a row toward your thumb"))
        composeRule.onNodeWithText("Swipe a row toward your thumb").performClick()

        composeRule.onAllNodesWithText("Open row popup").assertCountEquals(2)
        composeRule.onNodeWithText("Open app info").assertIsDisplayed()
        composeRule.onAllNodesWithText("Open an app").assertCountEquals(0)
    }
}
