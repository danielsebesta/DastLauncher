package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import dev.sebesta.dastlauncher.feature.glance.steps.StepsState
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import org.junit.Assert.assertEquals
import org.junit.Test

internal class GlanceSettingsPageTest : SettingsScreenTestBase() {
    @Test
    fun theStepsSwitchIsOfferedOnlyWithHealthConnect() {
        show(SettingsPreviewData.glance.withSteps(StepsState(available = true, on = false)))
        composeRule.onNodeWithText("Steps").performScrollTo()
        composeRule.onNodeWithText("Steps").performClick()

        assertEquals(listOf<SettingsEvent>(SettingsEvent.StepsChanged(on = true)), events)
    }

    @Test
    fun aPhoneWithoutHealthConnectHasNoStepsRowAndNoSearchResult() {
        val found = SettingsPreviewData.glance.copy(searchResults = listOf(SearchableSetting.Steps))
        show(found.withSteps(StepsState()))

        composeRule.onAllNodesWithText("Steps").assertCountEquals(0)
        assertEquals(emptyList<SearchableSetting>(), found.withSteps(StepsState()).searchResults)
        assertEquals(found.searchResults, found.withSteps(StepsState(available = true)).searchResults)
    }

    @Test
    fun theClockStyleRowOffersTheSameChoiceAsTheGlanceMenu() {
        show(SettingsPreviewData.glance)

        composeRule.onNodeWithText("Clock style").performScrollTo()
        composeRule.onNodeWithText("Clock style").performClick()
        composeRule.onAllNodesWithText("Bold two-line").onFirst().performClick()

        assertEquals(SettingsEvent.GlanceClockStyleSelected(GlanceClockStyle.BoldTwoLine), events.single())
    }

    @Test
    fun theClockTapRowOffersTheGlanceActionsWithoutLockScreen() {
        show(SettingsPreviewData.glance)

        composeRule.onNodeWithText("Clock tap opens").performScrollTo()
        composeRule.onNodeWithText("Clock tap opens").performClick()
        composeRule.onAllNodesWithText("Open search").onFirst().performClick()

        assertEquals(SettingsEvent.ClockTapActionSelected(GlanceTapAction.OpenSearch), events.single())
    }

    @Test
    fun theDateTapRowOffersLockScreenOnlyWhileTheServiceIsOn() {
        show(SettingsPreviewData.glance.copy(lockServiceEnabled = true))

        composeRule.onNodeWithText("Date tap opens").performScrollTo()
        composeRule.onNodeWithText("Date tap opens").performClick()
        composeRule.onAllNodesWithText("Lock screen").onFirst().performClick()

        assertEquals(SettingsEvent.DateTapActionSelected(GlanceTapAction.LockScreen), events.single())
    }

    @Test
    fun theTapPickerHidesLockScreenWhileTheServiceIsOff() {
        show(SettingsPreviewData.glance)

        composeRule.onNodeWithText("Clock tap opens").performScrollTo()
        composeRule.onNodeWithText("Clock tap opens").performClick()

        composeRule.onAllNodesWithText("Lock screen").assertCountEquals(0)
    }
}
