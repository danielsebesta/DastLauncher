package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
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
    fun everySectionIsListedAndTheWaitingOnesSaySo() {
        show()

        composeRule.onNodeWithText("Appearance").assertIsDisplayed()
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Coming soon"))
        composeRule.onAllNodesWithText("Coming soon").onFirst().assertIsDisplayed()
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("About"))
        composeRule.onNodeWithText("About").assertIsDisplayed()
    }

    @Test
    fun theRootListsTheEightGroupsInOrder() {
        show()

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

        var node = composeRule.onNodeWithText("Personalisation", useUnmergedTree = true)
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
    fun aWaitingSectionCannotBeOpened() {
        show()

        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Profiles and privacy"))
        composeRule.onNodeWithText("Profiles and privacy").assertIsNotEnabled()
        assertEquals(emptyList<SettingsEvent>(), events)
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
        composeRule.onNodeWithText("Personalisation").assertExists()

        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Personalisation").assertIsDisplayed()
    }
}
