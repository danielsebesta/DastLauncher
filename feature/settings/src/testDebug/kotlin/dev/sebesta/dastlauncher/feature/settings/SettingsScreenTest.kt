package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import dev.sebesta.dastlauncher.core.designsystem.theme.ListDensity
import dev.sebesta.dastlauncher.core.model.NoticeChannelRule
import dev.sebesta.dastlauncher.core.model.NoticeOptions
import dev.sebesta.dastlauncher.core.model.NoticeRule
import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.entry
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewTheme
import dev.sebesta.dastlauncher.feature.settings.ui.WALLPAPER_DIM_SAMPLE_TAG
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

internal class SettingsScreenTest : SettingsScreenTestBase() {
    @Test
    fun decliningTheQuietSummaryExplanationLeavesCollectionOff() {
        show(SettingsPreviewData.notifications)

        composeRule.onNodeWithText("Group quiet notifications").performScrollTo().performClick()
        composeRule.onNodeWithText("The list is lost", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Not now").performClick()

        assertEquals(emptyList<SettingsEvent>(), events)
    }

    @Test
    fun oneChannelCanBeFoundAndResetWithoutTouchingTheAppRule() {
        val news = NoticeChannelRule("org.chat:1", "News", NoticeRule.Summary)
        val promo = NoticeChannelRule("org.chat:2", null, NoticeRule.Hide)
        val chat = NoticeOptions("org.chat", "Chat", hasChannelRules = true, channels = listOf(news, promo))
        show(SettingsPreviewData.notifications.copy(noticeApps = listOf(chat, NoticeOptions("org.maps", "Maps"))))

        composeRule.onNodeWithText("Notification rules").performScrollTo().performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("news")
        composeRule.onNodeWithText("Maps").assertDoesNotExist()
        composeRule.onNodeWithText("Channel 2").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Reset rule for News").performScrollTo().performClick()

        val change = NoticeRuleChange(chat, NoticeRule.Default, wholeApp = false, resetChannel = news)
        assertEquals(listOf(SettingsEvent.NotificationRuleChanged(change)), events)
    }

    @Test
    fun clearingTheLastChannelExceptionKeepsTheAppInPlaceUntilThePickerCloses() {
        val rule = NoticeChannelRule("org.chat:1", "News", NoticeRule.Summary)
        val chat = NoticeOptions("org.chat", "Chat", hasChannelRules = true, channels = listOf(rule))
        val apps = List(25) { NoticeOptions("org.app$it", "App $it") }
        var state by mutableStateOf(SettingsPreviewData.notifications.copy(noticeApps = apps + chat))
        composeRule.setContent { SettingsPreviewTheme { SettingsScreen(state = state, onEvent = { events += it }) } }

        composeRule.onNodeWithText("Notification rules").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("Reset rule for News").performClick()
        state = state.copy(noticeApps = apps + chat.copy(hasChannelRules = false, channels = emptyList()))

        composeRule.onNodeWithText("Chat").assertIsDisplayed()
        composeRule.onNodeWithText("App 0").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Reset rule for News").assertDoesNotExist()
    }

    @Test
    fun rulesCanBeSetBeforeAnAppPostsANotification() {
        val chat = NoticeOptions("org.chat", "Chat")
        val maps = NoticeOptions("org.maps", "Maps")
        show(SettingsPreviewData.notifications.copy(noticeApps = listOf(chat, maps)))

        composeRule.onNodeWithText("Notification rules").performScrollTo().performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("org.maps")
        composeRule.onNodeWithText("Chat").assertDoesNotExist()
        composeRule.onNodeWithText("Maps").performClick()
        composeRule.onNodeWithText("Hide on Home").performScrollTo().performClick()

        val change = NoticeRuleChange(maps, NoticeRule.Hide, wholeApp = true)
        assertEquals(listOf(SettingsEvent.NotificationRuleChanged(change)), events)
    }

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
            "Home screen" to "Home app, suggestions, rotation",
            "Alphabet rail" to "Size, spacing, position",
            "Clock & header" to "Clock style, steps, Bluetooth",
            "Dast Button" to "Tap and swipe actions",
            "Modes" to "Schedules, NFC tags",
            "Notifications" to "Access, Do Not Disturb, summary",
            "Gestures" to "Swipes, taps, screen lock",
            "Search" to "Web search, contacts, calculator",
            "Backup & reset" to "Export, import, reset",
            "Setup guide" to "Tour and permissions",
            "Profiles & privacy" to "Private space",
            "About DastLauncher" to "Version, what\u2019s new, restart",
        )
        rows.forEach { (title, value) ->
            val row = hasText(title) and hasText(value, substring = true, ignoreCase = true) and hasClickAction()
            composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(row)
            composeRule.onNode(row).assertIsDisplayed()
        }
    }

    @Test
    fun theHomeActionAppearsOnlyWhenTheRoleIsMissingAndOpensSystemSettings() {
        var state by mutableStateOf(SettingsUiState())
        composeRule.setContent {
            SettingsPreviewTheme { SettingsScreen(state = state, onEvent = { events += it }) }
        }
        val action = composeRule.onNodeWithText("Set as home app")
        action.assertDoesNotExist()

        Snapshot.withMutableSnapshot { state = SettingsPreviewData.root.copy(isHomeApp = false) }
        action.assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Try DastLauncher").assertIsDisplayed().performClick()
        assertEquals(listOf(SettingsEvent.OpenHomeSettingsRequested, SettingsEvent.TryHomeRequested), events)

        Snapshot.withMutableSnapshot { state = SettingsPreviewData.root }
        action.assertDoesNotExist()
    }

    @Test
    fun theHomeActionDoesNotInterruptSearchResults() {
        show(SettingsPreviewData.root.copy(isHomeApp = false, searchQuery = "theme"))

        composeRule.onNodeWithText("Set as home app").assertDoesNotExist()
    }

    @Test
    fun aSectionRowOpensItsPage() {
        show()
        composeRule.onNodeWithText("Theme & wallpaper").performClick()

        assertEquals(listOf<SettingsEvent>(SettingsEvent.PageOpened(SettingsPage.Theme)), events)
    }

    @Test
    fun theSetupGuideStartsFromTheRoot() {
        show()
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Setup guide"))
        composeRule.onNodeWithText("Setup guide").performClick()

        assertEquals(listOf<SettingsEvent>(SettingsEvent.GuideRequested), events)
    }

    @Test
    fun sizeAndSpacingPreviewRespondsBeforeTheSaveCompletes() {
        val apps = listOf(entry("one", "One"), entry("two", "Two"), entry("three", "Three"))
        show(SettingsPreviewData.theme.copy(sampleApps = apps))
        val sample = composeRule.onNodeWithTag(WALLPAPER_DIM_SAMPLE_TAG)
        composeRule.onNodeWithText("Compact").performScrollTo().performClick()
        val compact = sample.fetchSemanticsNode().size.height
        composeRule.onNodeWithText("Spacious").performScrollTo().performClick()
        assertTrue(sample.fetchSemanticsNode().size.height > compact)
    }

    @Test
    fun densityPickerAndUndoSendTheirActions() {
        show(SettingsPreviewData.theme.copy(canUndoAppearance = true))
        composeRule.onNodeWithText("Spacious").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("Undo last appearance change").performClick()
        assertEquals(listOf(SettingsEvent.ListDensitySelected(ListDensity.Large), SettingsEvent.UndoAppearance), events)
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
