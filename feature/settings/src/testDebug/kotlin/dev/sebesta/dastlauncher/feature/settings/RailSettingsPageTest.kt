package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import org.junit.Assert.assertEquals
import org.junit.Test

internal class RailSettingsPageTest : SettingsScreenTestBase() {
    @Test
    fun theRailSwitchesToggleAtOnce() {
        show(SettingsPreviewData.rail)
        composeRule.onNode(hasText("Show alphabet rail") and hasClickAction()).performScrollTo().performClick()
        composeRule.onNodeWithText("Rail moves with your finger").performScrollTo().performClick()
        composeRule.onNodeWithText("Show letters on Home").performScrollTo().performClick()
        composeRule.onNodeWithText("Haptic feedback").performScrollTo().performClick()
        composeRule.onNodeWithText("Sort by usage").performScrollTo().performClick()

        assertEquals(
            listOf<SettingsEvent>(
                SettingsEvent.ShowRailChanged(on = false),
                SettingsEvent.RailFollowsFingerChanged(on = true),
                SettingsEvent.ShowRailLettersOnHomeChanged(on = false),
                SettingsEvent.TickPerLetterChanged(on = false),
                SettingsEvent.SortWithinSectionByUsageChanged(on = true),
            ),
            events,
        )
    }

    @Test
    fun theThumbSideRowAppliesTheChoiceItOffers() {
        show(SettingsPreviewData.rail)
        composeRule.onNodeWithText("Position").performClick()
        composeRule.onAllNodesWithText("Right").onFirst().performClick()

        assertEquals(SettingsEvent.ThumbSideSelected(ThumbSide.Right), events.single())
    }
}
