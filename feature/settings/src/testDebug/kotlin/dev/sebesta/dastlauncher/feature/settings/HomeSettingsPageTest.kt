package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.sebesta.dastlauncher.data.settings.HomeRotation
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import org.junit.Assert.assertEquals
import org.junit.Test

internal class HomeSettingsPageTest : SettingsScreenTestBase() {
    @Test
    fun theHomeSwitchesToggleAtOnce() {
        show(SettingsPreviewData.home)
        composeRule.onNodeWithText("Show favorite names").performScrollTo().performClick()
        composeRule.onNodeWithText("Suggested apps").performScrollTo().performClick()

        assertEquals(
            listOf<SettingsEvent>(
                SettingsEvent.ShowFavouriteLabelsChanged(on = true),
                SettingsEvent.ShowSuggestionsChanged(on = false),
            ),
            events,
        )
    }

    @Test
    fun theHomePageStatesTheRole() {
        show(SettingsPreviewData.home)

        composeRule.onNodeWithText("Not set as default").assertIsDisplayed()
    }

    @Test
    fun theHideStatusBarSwitchTogglesAtOnce() {
        show(SettingsPreviewData.home)

        composeRule.onNodeWithText("Hide status bar").performScrollTo()
        composeRule.onNodeWithText("Hide status bar").performClick()

        assertEquals(listOf(SettingsEvent.HideStatusBarChanged(on = true)), events)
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
    fun theHomeScreenAppRowAsksTheHostForTheSystemPage() {
        show(SettingsPreviewData.home)
        composeRule.onNodeWithText("Default home app").performClick()

        assertEquals(SettingsEvent.OpenHomeSettingsRequested, events.single())
    }
}
