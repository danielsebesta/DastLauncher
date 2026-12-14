package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.sebesta.dastlauncher.data.icons.preset.IconSourcePreset
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

internal class IconPackPickerPageTest : SettingsScreenTestBase() {
    @Test
    fun listsPresetsBeforeInstalledPacksAndDedupesSystem() {
        show(SettingsPreviewData.iconPacks)

        composeRule.onNodeWithText("System icons").assertIsDisplayed()
        composeRule.onNodeWithText("Material You").assertIsDisplayed()
        // No Material Symbols row yet: there is no global symbols-default loader support to apply it with.
        assertEquals(0, composeRule.onAllNodesWithText("Material Symbols").fetchSemanticsNodes().size)
        composeRule.onNodeWithText("Basic icons").assertIsDisplayed()
        composeRule.onNodeWithText("Themed icons").assertIsDisplayed()

        // Preset System replaces the old standalone System row (one label only).
        assertEquals(1, composeRule.onAllNodesWithText("System icons").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("System", substring = false).fetchSemanticsNodes().size)
    }

    @Test
    fun presetsAppearBeforeInstalledPacksInOrder() {
        show(SettingsPreviewData.iconPacks)

        val labels = listOf(
            "System icons",
            "Material You",
            "Basic icons",
            "Themed icons",
        )
        val positions = labels.map { label ->
            composeRule.onNodeWithText(label).fetchSemanticsNode().positionInRoot.y
        }
        assertTrue(positions.zipWithNext().all { (a, b) -> a < b })
    }

    @Test
    fun selectingMaterialYouEmitsThePresetEvent() {
        show(SettingsPreviewData.iconPacks)

        composeRule.onNodeWithText("Material You").performClick()

        assertEquals(SettingsEvent.IconSourcePresetSelected(IconSourcePreset.MaterialYou), events.single())
    }

    @Test
    fun selectingAnInstalledPackStillEmitsIconPackSelected() {
        show(SettingsPreviewData.iconPacks)

        composeRule.onNodeWithText("Themed icons").performClick()

        assertEquals(SettingsEvent.IconPackSelected("org.example.themed"), events.single())
    }

    @Test
    fun materialYouPresetIsShownWhenThemedAndNoPack() {
        show(
            SettingsPreviewData.iconPacks.copy(
                appearance = AppearanceSettings(themedIcons = true),
                selectedIconPacks = emptyList(),
            ),
        )

        composeRule.onNodeWithText("Material You").assertIsDisplayed()
        assertEquals(
            IconSourcePreset.MaterialYou,
            selectedIconSourcePreset(emptyList(), themedIcons = true),
        )
    }
}
