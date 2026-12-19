package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import org.junit.Assert.assertEquals
import org.junit.Test

internal class ThemedIconsAppearancePageTest : SettingsScreenTestBase() {
    @Test
    fun theThemedIconsRowIsShownOnAppearance() {
        show(SettingsPreviewData.appearance)

        scrollToThemedIcons()
        composeRule.onNodeWithText("Themed icons").assertIsDisplayed()
    }

    @Test
    fun theThemedIconsRowTogglesAtOnce() {
        show(SettingsPreviewData.appearance)

        scrollToThemedIcons()
        composeRule.onNodeWithText("Themed icons").performClick()

        assertEquals(listOf(SettingsEvent.ThemedIconsChanged(on = true)), events)
    }

    private fun scrollToThemedIcons() {
        composeRule.onNodeWithText("Themed icons").performScrollTo()
    }
}
