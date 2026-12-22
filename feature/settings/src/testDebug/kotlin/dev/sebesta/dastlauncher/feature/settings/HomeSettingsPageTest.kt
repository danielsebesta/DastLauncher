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
import dev.sebesta.dastlauncher.feature.glance.steps.StepsState
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import org.junit.Assert.assertEquals
import org.junit.Test

internal class HomeSettingsPageTest : SettingsScreenTestBase() {
    @Test
    fun theHomeSwitchesToggleAtOnce() {
        show(SettingsPreviewData.home)
        composeRule.onNodeWithText("Show favorite names").performScrollTo()
        composeRule.onNodeWithText("Show favorite names").performClick()
        composeRule.onNodeWithText("Alphabet rail").performScrollTo()
        composeRule.onNodeWithText("Alphabet rail").performClick()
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
    fun theStepsSwitchIsOfferedOnlyWithHealthConnect() {
        show(SettingsPreviewData.home.withSteps(StepsState(available = true, on = false)))
        composeRule.onNodeWithText("Steps").performScrollTo()
        composeRule.onNodeWithText("Steps").performClick()

        assertEquals(listOf<SettingsEvent>(SettingsEvent.StepsChanged(on = true)), events)
    }

    @Test
    fun aPhoneWithoutHealthConnectHasNoStepsRowAndNoSearchResult() {
        val found = SettingsPreviewData.home.copy(searchResults = listOf(SearchableSetting.Steps))
        show(found.withSteps(StepsState()))

        composeRule.onAllNodesWithText("Steps").assertCountEquals(0)
        assertEquals(emptyList<SearchableSetting>(), found.withSteps(StepsState()).searchResults)
        assertEquals(found.searchResults, found.withSteps(StepsState(available = true)).searchResults)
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

        composeRule.onNodeWithText("Not set as default").assertIsDisplayed()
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

        composeRule.onNodeWithText("Hide status bar").performScrollTo()
        composeRule.onNodeWithText("Hide status bar").performClick()

        assertEquals(listOf(SettingsEvent.HideStatusBarChanged(on = true)), events)
    }

    @Test
    fun theHomeScreenAppRowAsksTheHostForTheSystemPage() {
        show(SettingsPreviewData.home)
        composeRule.onNodeWithText("Default home app").performClick()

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
