package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.semantics.SemanticsProperties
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

        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Backup and guide"))
        composeRule.onNodeWithText("Profiles and privacy").assertDoesNotExist()
        composeRule.onNodeWithText("Coming soon").assertDoesNotExist()
    }

    @Test
    fun theRootListsEverySectionWithItsCurrentValue() {
        show(SettingsPreviewData.root.copy(privateSpaceSupported = true))

        val rows = listOf(
            "Theme and wallpaper" to "System \u00b7 Wallpaper dim 25%",
            "Icons" to "Material You",
            "Text and language" to "Allo",
            "Home screen" to "DastLauncher is your home app",
            "Alphabet rail" to "Thumb side",
            "Clock and header" to "Clock style \u00b7 Default",
            "Dast Button" to "Search",
            "Modes" to "Automatic",
            "Notifications" to "Notification access \u00b7 Off",
            "Gestures" to "Swipe up",
            "Search" to "",
            "Backup and reset" to "Save to a file",
            "Setup guide" to "again",
            "Profiles and privacy" to "Private space",
            "What's new" to "Version 0.1.0",
            "Restart launcher" to "Nothing is deleted",
            "About DastLauncher" to "source",
        )
        rows.forEach { (title, value) ->
            val row = hasText(title) and hasText(value, substring = true, ignoreCase = true) and hasClickAction()
            composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(row)
            composeRule.onNode(row).assertIsDisplayed()
        }
    }

    @Test
    fun aRemovedIconPackIsNotNamedByItsPackage() {
        show(SettingsPreviewData.root.copy(selectedIconPacks = listOf("org.example.removed")))

        composeRule.onNodeWithText("Global icon pack").assertIsDisplayed()
        composeRule.onNodeWithText("org.example.removed", substring = true).assertDoesNotExist()
    }

    @Test
    fun rootHeadersAreHeadings() {
        show()

        var node = composeRule.onNodeWithText("Appearance and icons", useUnmergedTree = true)
            .fetchSemanticsNode()
        var isHeading = false
        repeat(6) {
            if (!isHeading) {
                isHeading = try {
                    node.config[SemanticsProperties.Heading]
                    true
                } catch (_: IllegalStateException) {
                    false
                }
                node = node.parent ?: return@repeat
            }
        }
        assertEquals(true, isHeading)
    }

    @Test
    fun aSectionRowOpensItsPage() {
        show()
        composeRule.onNodeWithText("Theme and wallpaper").performClick()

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

        composeRule.onNodeWithText("Theme and wallpaper").assertIsDisplayed()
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
        composeRule.onNodeWithText("Appearance and icons").assertExists()

        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Appearance and icons").assertIsDisplayed()
    }
}
