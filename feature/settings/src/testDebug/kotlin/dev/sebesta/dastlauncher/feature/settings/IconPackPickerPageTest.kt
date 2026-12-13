package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import org.junit.Assert.assertEquals
import org.junit.Test

internal class IconPackPickerPageTest : SettingsScreenTestBase() {
    @Test
    fun listsSystemAndInstalledPacksAndSelectsThePackTapped() {
        show(SettingsPreviewData.iconPacks)

        composeRule.onNodeWithText("System").assertIsDisplayed()
        composeRule.onNodeWithText("Basic icons").assertIsDisplayed()
        composeRule.onNodeWithText("Themed icons").performClick()

        assertEquals(SettingsEvent.IconPackSelected("org.example.themed"), events.single())
    }
}
