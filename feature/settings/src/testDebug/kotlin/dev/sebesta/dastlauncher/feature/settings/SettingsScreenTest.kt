package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCatalog
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewTheme
import org.junit.Assert.assertEquals
import org.junit.Test

internal class SettingsScreenTest : SettingsScreenTestBase() {
    @Test
    fun aSectionWithNoPageOnThisDeviceIsNotListed() {
        show(SettingsPreviewData.root.copy(privateSpaceSupported = false))

        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("About"))
        composeRule.onNodeWithText("Profiles and privacy").assertDoesNotExist()
        composeRule.onNodeWithText("Coming soon").assertDoesNotExist()
    }

    @Test
    fun theRootListsTheEightGroupsInOrder() {
        show(SettingsPreviewData.root.copy(privateSpaceSupported = true))

        val titles = listOf(
            "Appearance",
            "Home",
            "Search",
            "Notifications and media",
            "Gestures",
            "Profiles and privacy",
            "Backup and reset",
            "About",
        )
        titles.forEach { title ->
            composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(title))
            composeRule.onNodeWithText(title).assertIsDisplayed()
        }
    }

    @Test
    fun rootHeadersAreHeadingsAndSectionBadgesAreDecorative() {
        show()

        var node = composeRule.onNodeWithText("Personalization", useUnmergedTree = true)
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
        val appearanceGlyph = String(Character.toChars(checkNotNull(MaterialSymbolCatalog.codepointOf("image"))))
        composeRule.onNodeWithText(appearanceGlyph).assertDoesNotExist()
    }

    @Test
    fun aSectionRowOpensItsPage() {
        show()
        composeRule.onNodeWithText("Appearance").performClick()

        assertEquals(listOf<SettingsEvent>(SettingsEvent.PageOpened(SettingsPage.Appearance)), events)
    }

    @Test
    fun aPageShowsItsTitleAndTheWayBack() {
        show(SettingsPreviewData.appearance)

        composeRule.onNodeWithText("Appearance").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(SettingsEvent.PageClosed, events.single())
    }

    @Test
    fun closingASubPageKeepsItsTitleComposedDuringCrossfadeAndSettlesOnRoot() {
        var state by mutableStateOf(SettingsPreviewData.about)
        composeRule.setContent {
            SettingsPreviewTheme { SettingsScreen(state = state, onEvent = {}) }
        }
        composeRule.onNodeWithText("About").assertIsDisplayed()

        composeRule.mainClock.autoAdvance = false
        Snapshot.withMutableSnapshot { state = SettingsPreviewData.root }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithText("About").assertExists()
        composeRule.onNodeWithText("Personalization").assertExists()

        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Personalization").assertIsDisplayed()
    }
}
