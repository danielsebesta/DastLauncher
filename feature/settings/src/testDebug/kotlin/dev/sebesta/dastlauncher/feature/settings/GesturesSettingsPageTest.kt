package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

internal class GesturesSettingsPageTest : SettingsScreenTestBase() {
    @Test
    fun choosingLockScreenStoresItAndOpensTheDisclosure() {
        show(SettingsPreviewData.gestures)
        composeRule.onNodeWithText("Swipe up on home").performClick()
        composeRule.onAllNodesWithText("Needs Lock screen service", substring = true).onFirst()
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
    fun aWorkCopyBoundToAGestureReadsWithItsOwnLabel() {
        val personal = SettingsPreviewData.gestures.gestureAppOptions.first()
        val work = personal.copy(profileSerial = 10, label = "Work Maps", profile = BoundAppProfile.Work)
        val state = SettingsPreviewData.gestures.copy(
            gestureAppOptions = listOf(personal, work),
            gestures = SettingsPreviewData.gestures.gestures.copy(
                doubleTap = GestureAction.OpenApp(work.packageName, work.activityName, BoundAppProfile.Work),
            ),
        )
        show(state)

        composeRule.onNodeWithText("Work Maps").assertIsDisplayed()
    }

    @Test
    fun resetGesturesAsksBeforeItResets() {
        show(SettingsPreviewData.gestures)
        composeRule.onNodeWithText("Reset gestures").performScrollTo().performClick()
        assertTrue(events.isEmpty())

        composeRule.onNodeWithText("Reset").performClick()

        assertEquals(listOf<SettingsEvent>(SettingsEvent.GesturesResetRequested), events)
    }

    @Test
    fun theLockServiceRowTurnsOnThroughTheDisclosure() {
        show(SettingsPreviewData.gestures)
        composeRule.onNodeWithText("Off").performScrollTo()
        composeRule.onNodeWithText("Off").assertIsDisplayed()
        composeRule.onNodeWithText("Lock screen service").performScrollTo().performClick()

        composeRule.onNodeWithText("Allow DastLauncher to lock the screen?").assertIsDisplayed()
        assertTrue(events.isEmpty())
    }

    @Test
    fun rowSwipesAreNamedByTheirDirectionOnBothSides() {
        val bindings = SettingsPreviewData.gestures.gestures.copy(
            rowSwipeTowardThumb = GestureAction.OpenAppInfo,
            rowSwipeTowardOther = GestureAction.Nothing,
        )
        val home = SettingsPreviewData.gestures.home.copy(thumbSide = ThumbSide.Left)
        show(SettingsPreviewData.gestures.copy(gestures = bindings, home = home))

        composeRule.onNode(hasText("Swipe row left") and hasText("Open app info")).assertExists()
        composeRule.onNode(hasText("Swipe row right") and hasText("Nothing")).assertExists()
    }

    @Test
    fun rowSwipesOfferOnlyRowActions() {
        show(SettingsPreviewData.gestures)
        composeRule.onNodeWithText("Swipe row right").performScrollTo()
        composeRule.onNodeWithText("Swipe row right").performClick()

        composeRule.onAllNodesWithText("Notifications and shortcuts").assertCountEquals(3)
        composeRule.onNodeWithText("Open app info").assertIsDisplayed()
        composeRule.onAllNodesWithText("Open an app").assertCountEquals(0)
    }
}
