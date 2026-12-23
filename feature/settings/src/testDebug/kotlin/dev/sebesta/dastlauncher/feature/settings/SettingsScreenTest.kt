package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewTheme
import org.junit.Assert.assertEquals
import org.junit.Test

internal class SettingsScreenTest : SettingsScreenTestBase() {
    @Test
    fun aSectionWithNoPageOnThisDeviceIsNotListed() {
        show(SettingsPreviewData.root.copy(privateSpaceSupported = false))

        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Setup guide"))
        composeRule.onNodeWithText("Profiles & privacy").assertDoesNotExist()
        composeRule.onNodeWithText("Coming soon").assertDoesNotExist()
    }

    @Test
    fun theRootSaysWhatEverySectionIsFor() {
        show(SettingsPreviewData.root.copy(privateSpaceSupported = true))

        val rows = listOf(
            "Theme & wallpaper" to "Dark theme, dimming",
            "Icons" to "Icon pack, shape",
            "Text & language" to "Font, size, language",
            "Home screen" to "Favorites, suggestions, rotation",
            "Alphabet rail" to "Thumb side, vibration, sorting",
            "Clock & header" to "Clock style, steps, Bluetooth",
            "Dast Button" to "Tap and swipe actions",
            "Modes" to "Schedules, NFC tags",
            "Notifications" to "Badges, previews, summary",
            "Gestures" to "Swipes, taps, screen lock",
            "Search" to "Web search, contacts, calculator",
            "Backup & reset" to "Export, import, reset",
            "Setup guide" to "Tour and permissions",
            "Profiles & privacy" to "Private space",
            "What's new" to "Recent changes",
            "Restart launcher" to "Your data stays",
            "About DastLauncher" to "Version, license, source code",
        )
        rows.forEach { (title, value) ->
            val row = hasText(title) and hasText(value, substring = true, ignoreCase = true) and hasClickAction()
            composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(row)
            composeRule.onNode(row).assertIsDisplayed()
        }
    }

    @Test
    fun aSectionRowOpensItsPage() {
        show()
        composeRule.onNodeWithText("Theme & wallpaper").performClick()

        assertEquals(listOf<SettingsEvent>(SettingsEvent.PageOpened(SettingsPage.Theme)), events)
    }

    @Test
    fun theAboutGroupReopensWhatsNewAndRestartsTheLauncher() {
        show()
        listOf("What's new", "Restart launcher", "Setup guide").forEach { title ->
            composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(title))
            composeRule.onNodeWithText(title).performClick()
        }

        assertEquals(
            listOf<SettingsEvent>(
                SettingsEvent.WhatsNewRequested,
                SettingsEvent.RestartRequested,
                SettingsEvent.GuideRequested,
            ),
            events,
        )
    }

    @Test
    fun aPageShowsItsTitleAndTheWayBack() {
        show(SettingsPreviewData.theme)

        composeRule.onNodeWithText("Theme & wallpaper").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(SettingsEvent.PageClosed, events.single())
    }

    @Test
    fun closingASubPageKeepsItsTitleComposedDuringCrossfadeAndSettlesOnRoot() {
        var state by mutableStateOf(SettingsPreviewData.about)
        composeRule.setContent {
            SettingsPreviewTheme { SettingsScreen(state = state, onEvent = {}) }
        }
        composeRule.onNodeWithText("About DastLauncher").assertIsDisplayed()

        composeRule.mainClock.autoAdvance = false
        Snapshot.withMutableSnapshot { state = SettingsPreviewData.root }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithText("About DastLauncher").assertExists()
        composeRule.onNodeWithText("Search settings").assertExists()

        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Search settings").assertIsDisplayed()
    }
}
