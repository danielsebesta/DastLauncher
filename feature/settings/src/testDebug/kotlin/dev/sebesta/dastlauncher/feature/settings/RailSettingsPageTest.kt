package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import org.junit.Assert.assertEquals
import org.junit.Test

internal class RailSettingsPageTest : SettingsScreenTestBase() {
    @Test
    fun theRailSwitchesToggleAtOnce() {
        show(SettingsPreviewData.rail)
        composeRule.onNode(hasText("Show alphabet rail") and hasClickAction()).performScrollTo().performClick()
        composeRule.onNodeWithText("Show letters on Home").performScrollTo().performClick()
        composeRule.onNodeWithText("Haptic feedback").performScrollTo().performClick()
        composeRule.onNodeWithText("Sort by usage").performScrollTo().performClick()

        assertEquals(
            listOf<SettingsEvent>(
                SettingsEvent.ShowRailChanged(on = false),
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
        composeRule.onNodeWithText("Position").performScrollTo().performClick()
        composeRule.onAllNodesWithText("Right").onFirst().performClick()

        assertEquals(SettingsEvent.ThumbSideSelected(ThumbSide.Right), events.single())
    }

    @Test
    fun eachSliderChangesOnlyItsOwnValue() {
        show(SettingsPreviewData.rail)

        slide("Letter size", 21f)
        slide("Letter spacing", 40f)

        assertEquals(
            listOf<SettingsEvent>(
                SettingsEvent.RailLookChanged(RailLook(letterSp = 21)),
                SettingsEvent.RailLookChanged(RailLook(spacingPercent = 40)),
            ),
            events,
        )
    }

    @Test
    fun thePreviewIsOneSentenceAndTheLetterSizeReadsWithItsUnit() {
        show(SettingsPreviewData.rail)

        composeRule.onNodeWithContentDescription("Preview of the alphabet rail with the chosen letter size and spacing")
            .assertExists()
        composeRule.onNodeWithContentDescription("Letter size")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "${RailLook().letterSp} sp"))
    }

    private fun slide(title: String, value: Float) {
        composeRule.onNodeWithContentDescription(title).performScrollTo()
            .performSemanticsAction(SemanticsActions.SetProgress) { it(value) }
    }
}
