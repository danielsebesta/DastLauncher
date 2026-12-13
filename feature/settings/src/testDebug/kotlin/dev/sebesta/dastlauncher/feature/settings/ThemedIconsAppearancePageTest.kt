package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import org.junit.Assert.assertEquals
import org.junit.Test

/** The themed-icons row on the Appearance page: shown by its title, and toggling it sends the choice at once. */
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

    /** The row sits below the first screenful, so only scrolling the list to it composes it. */
    private fun scrollToThemedIcons() {
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Themed icons"))
    }
}
