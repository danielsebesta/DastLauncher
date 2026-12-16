package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.settings.HomeRotation
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import org.junit.Assert.assertEquals
import org.junit.Test

internal class HomeSettingsPageTest : SettingsScreenTestBase() {
    @Test
    fun theHomeSwitchesToggleAtOnce() {
        show(SettingsPreviewData.home)
        composeRule.onNodeWithText("Show favourite names").performScrollTo()
        composeRule.onNodeWithText("Show favourite names").performClick()
        composeRule.onNodeWithText("Show the rail").performScrollTo()
        composeRule.onNodeWithText("Show the rail").performClick()
        composeRule.onNodeWithText("Vibrate on each letter").performScrollTo()
        composeRule.onNodeWithText("Vibrate on each letter").performClick()

        assertEquals(
            listOf<SettingsEvent>(
                SettingsEvent.ShowFavouriteLabelsChanged(on = true),
                SettingsEvent.ShowRailChanged(on = false),
                SettingsEvent.TickPerLetterChanged(on = false),
            ),
            events,
        )
    }

    @Test
    fun theSuggestionAndUsageSortSwitchesToggleAtOnce() {
        show(SettingsPreviewData.home)

        composeRule.onNodeWithText("Suggested apps").performScrollTo()
        composeRule.onNodeWithText("Suggested apps").performClick()
        composeRule.onNodeWithText("Sort each letter by usage").performScrollTo()
        composeRule.onNodeWithText("Sort each letter by usage").performClick()

        assertEquals(
            listOf<SettingsEvent>(
                SettingsEvent.ShowSuggestionsChanged(on = false),
                SettingsEvent.SortWithinSectionByUsageChanged(on = true),
            ),
            events,
        )
    }

    @Test
    fun theHomePageStatesTheRoleAndOffersTheThumbSide() {
        show(SettingsPreviewData.home)

        composeRule.onNodeWithText("DastLauncher is not your home screen").assertIsDisplayed()
        composeRule.onNodeWithText("Thumb side").performClick()
        composeRule.onAllNodesWithText("Right").onFirst().performClick()

        assertEquals(SettingsEvent.ThumbSideSelected(ThumbSide.Right), events.single())
    }

    @Test
    fun theClockStyleRowOffersTheSameChoiceAsTheGlanceMenu() {
        show(SettingsPreviewData.home)

        composeRule.onNodeWithText("Clock style").performScrollTo()
        composeRule.onNodeWithText("Clock style").performClick()
        composeRule.onAllNodesWithText("Bold two-line").onFirst().performClick()

        assertEquals(SettingsEvent.GlanceClockStyleSelected(GlanceClockStyle.BoldTwoLine), events.single())
    }

    @Test
    fun theRotationRowOffersBothChoices() {
        show(SettingsPreviewData.home)

        composeRule.onNodeWithText("Rotation").performScrollTo()
        composeRule.onNodeWithText("Rotation").performClick()
        composeRule.onAllNodesWithText("Portrait only").onFirst().performClick()

        assertEquals(SettingsEvent.HomeRotationSelected(HomeRotation.PortraitOnly), events.single())
    }

    @Test
    fun theHideStatusBarSwitchTogglesAtOnce() {
        show(SettingsPreviewData.home)

        composeRule.onNodeWithText("Hide the status bar").performScrollTo()
        composeRule.onNodeWithText("Hide the status bar").performClick()

        assertEquals(listOf(SettingsEvent.HideStatusBarChanged(on = true)), events)
    }

    @Test
    fun theHomeScreenAppRowAsksTheHostForTheSystemPage() {
        show(SettingsPreviewData.home)
        composeRule.onNodeWithText("Home screen app").performClick()

        assertEquals(SettingsEvent.OpenHomeSettingsRequested, events.single())
    }

    @Test
    fun theClockTapRowOffersTheGlanceActionsWithoutLockScreen() {
        show(SettingsPreviewData.home)

        composeRule.onNodeWithText("Clock tap opens").performScrollTo()
        composeRule.onNodeWithText("Clock tap opens").performClick()
        composeRule.onAllNodesWithText("Open search").onFirst().performClick()

        assertEquals(SettingsEvent.ClockTapActionSelected(GlanceTapAction.OpenSearch), events.single())
    }

    @Test
    fun theDateTapRowOffersLockScreenOnlyWhileTheServiceIsOn() {
        show(SettingsPreviewData.home.copy(lockServiceEnabled = true))

        composeRule.onNodeWithText("Date tap opens").performScrollTo()
        composeRule.onNodeWithText("Date tap opens").performClick()
        composeRule.onAllNodesWithText("Lock screen").onFirst().performClick()

        assertEquals(SettingsEvent.DateTapActionSelected(GlanceTapAction.LockScreen), events.single())
    }

    @Test
    fun theTapPickerHidesLockScreenWhileTheServiceIsOff() {
        show(SettingsPreviewData.home)

        composeRule.onNodeWithText("Clock tap opens").performScrollTo()
        composeRule.onNodeWithText("Clock tap opens").performClick()

        composeRule.onAllNodesWithText("Lock screen").assertCountEquals(0)
    }
}
