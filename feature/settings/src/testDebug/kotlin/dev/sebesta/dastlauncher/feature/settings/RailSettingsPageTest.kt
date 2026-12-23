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
        composeRule.onNode(hasText("Alphabet rail") and hasClickAction()).performScrollTo().performClick()
        composeRule.onNodeWithText("Vibrate on each letter").performScrollTo().performClick()
        composeRule.onNodeWithText("Sort each letter by usage").performScrollTo().performClick()

        assertEquals(
            listOf<SettingsEvent>(
                SettingsEvent.ShowRailChanged(on = false),
                SettingsEvent.TickPerLetterChanged(on = false),
                SettingsEvent.SortWithinSectionByUsageChanged(on = true),
            ),
            events,
        )
    }

    @Test
    fun theThumbSideRowAppliesTheChoiceItOffers() {
        show(SettingsPreviewData.rail)
        composeRule.onNodeWithText("Thumb side").performClick()
        composeRule.onAllNodesWithText("Right").onFirst().performClick()

        assertEquals(SettingsEvent.ThumbSideSelected(ThumbSide.Right), events.single())
    }
}
