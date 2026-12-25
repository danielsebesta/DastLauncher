package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import org.junit.Assert.assertEquals
import org.junit.Test

internal class DastButtonSettingsTest : SettingsScreenTestBase() {
    private val state = SettingsPreviewData.dastButton.copy(
        gestureAppOptions = SettingsPreviewData.gestures.gestureAppOptions,
    )

    @Test
    fun theSwitchTurnsTheButtonOffWithItsActionsKept() {
        show(state)

        composeRule.onNodeWithText("Show Dast Button").performScrollTo().performClick()

        assertEquals(listOf(SettingsEvent.DastButtonChanged(DastButtonSettings(enabled = false))), events)
    }

    @Test
    fun theTapRowPicksAnActionFromTheSheet() {
        show(state)

        composeRule.onNodeWithText("Tap").performScrollTo().performClick()
        pick("Flashlight")

        assertEquals(
            listOf(SettingsEvent.DastButtonChanged(DastButtonSettings(tap = DastButtonAction.Flashlight))),
            events,
        )
    }

    @Test
    fun theSwipeUpCanRunNothing() {
        show(state)

        composeRule.onNodeWithText("Swipe up").performScrollTo().performClick()
        pick("Nothing")

        assertEquals(
            listOf(SettingsEvent.DastButtonChanged(DastButtonSettings(swipeUp = DastButtonAction.Nothing))),
            events,
        )
    }

    @Test
    fun lockScreenWhileItsServiceIsOffIsPickedAndExplainsTheService() {
        show(state.copy(lockServiceEnabled = false))

        composeRule.onNodeWithText("Tap").performScrollTo().performClick()
        pick("Lock screen")
        composeRule.onNodeWithText("Allow DastLauncher to lock the screen?").assertIsDisplayed()
        composeRule.onNodeWithText("Continue").performClick()

        val picked = events.first() as SettingsEvent.DastButtonChanged
        assertEquals(DastButtonAction.LockScreen, picked.button.tap)
        assertEquals(SettingsEvent.OpenAccessibilitySettingsRequested, events.last())
    }

    @Test
    fun anAppComesFromTheAppPicker() {
        show(state)

        composeRule.onNodeWithText("Tap").performScrollTo().performClick()
        pick("An app")
        composeRule.onNodeWithText("Maps").performClick()

        val maps = GestureAction.OpenApp("com.example.maps", "com.example.maps.Main", BoundAppProfile.Personal)
        assertEquals(
            listOf(SettingsEvent.DastButtonChanged(DastButtonSettings(tap = DastButtonAction.OpenApp(maps)))),
            events,
        )
    }

    @Test
    fun theTapRowNamesTheChosenApp() {
        val maps = GestureAction.OpenApp("com.example.maps", "com.example.maps.Main", BoundAppProfile.Personal)
        show(state.copy(home = state.home.copy(dastButton = DastButtonSettings(tap = DastButtonAction.OpenApp(maps)))))

        composeRule.onNodeWithText("Maps").performScrollTo()
    }

    private fun pick(title: String) {
        composeRule.onAllNodes(hasScrollAction()).onLast().performScrollToNode(hasText(title))
        composeRule.onAllNodesWithText(title).onFirst().performClick()
    }
}
