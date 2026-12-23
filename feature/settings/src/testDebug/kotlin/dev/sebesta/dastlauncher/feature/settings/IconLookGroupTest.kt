package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.abs

internal class IconLookGroupTest : SettingsScreenTestBase() {
    @Test
    fun theIconShapeRowAppliesTheChoiceItOffers() {
        show(SettingsPreviewData.icons)
        composeRule.onNodeWithText("Icon shape").performScrollTo()
        composeRule.onNodeWithText("Icon shape").performClick()
        val steps = AppIconShape.Squircle.ordinal - SettingsPreviewData.icons.appearance.iconShape.ordinal
        val arrow = if (steps >= 0) "Next shape" else "Previous shape"
        repeat(abs(steps)) { composeRule.onNodeWithContentDescription(arrow).performClick() }
        composeRule.onNodeWithText("Squircle").assertIsDisplayed()
        composeRule.onNodeWithText("Apply").performClick()

        assertEquals(SettingsEvent.IconShapeSelected(AppIconShape.Squircle), events.single())
    }
}
