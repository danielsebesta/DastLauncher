package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackOption
import dev.sebesta.dastlauncher.data.icons.preset.IconSourcePreset
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.UnknownAppIconFallback
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewTheme
import dev.sebesta.dastlauncher.feature.settings.ui.IconPackPickerPage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.robolectric.annotation.Config

@Config(qualifiers = "w360dp-h1200dp-xhdpi")
internal class IconPackPickerPageTest : SettingsScreenTestBase() {
    @Before
    fun clearEvents() {
        events.clear()
    }

    private fun showPicker(state: SettingsUiState) {
        composeRule.setContent {
            SettingsPreviewTheme {
                IconPackPickerPage(state = state, onEvent = { events += it })
            }
        }
    }

    @Test
    fun listsPresetsBeforeInstalledPacksAndDedupesSystem() {
        show(SettingsPreviewData.iconPacks)

        composeRule.onNodeWithText("System icons").assertIsDisplayed()
        composeRule.onNodeWithText("Material You").assertIsDisplayed()
        composeRule.onNodeWithText("Material Symbols").assertIsDisplayed()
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
            "Material Symbols",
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
    fun failingExternalPackPreviewDoesNotCrashPickerComposition() {
        val state = SettingsPreviewData.iconPacks.copy(
            installedIconPacks = listOf(
                InstalledIconPackOption("org.example.broken", "Broken preview", themed = false),
            ),
        )
        composeRule.setContent {
            SettingsPreviewTheme {
                IconPackPickerPage(
                    state = state,
                    onEvent = {},
                    onLoadPreview = { throw SecurityException("pack was removed during preview") },
                )
            }
        }

        composeRule.waitForIdle()

        composeRule.onNodeWithText("Broken preview").assertIsDisplayed()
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

    @Test
    fun unknownAppsChoicesShowForMaterialSymbols() {
        showPicker(
            SettingsPreviewData.iconPacks.copy(
                appearance = AppearanceSettings(materialSymbolsDefault = true),
                selectedIconPacks = emptyList(),
            ),
        )
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Unknown apps").assertIsDisplayed()
        composeRule.onNodeWithText("Monogram").assertIsDisplayed()
        composeRule.onNodeWithText("Ring").assertIsDisplayed()
    }

    @Test
    fun unknownAppsChoicesHideWithoutMaterialSymbols() {
        showPicker(SettingsPreviewData.iconPacks)
        assertEquals(0, composeRule.onAllNodesWithText("Unknown apps").fetchSemanticsNodes().size)
    }

    @Test
    fun selectingRingEmitsUnknownAppFallbackEvent() {
        showPicker(
            SettingsPreviewData.iconPacks.copy(
                appearance = AppearanceSettings(
                    materialSymbolsDefault = true,
                    unknownAppIconFallback = UnknownAppIconFallback.Monogram,
                ),
                selectedIconPacks = emptyList(),
            ),
        )
        composeRule.onNodeWithText("Ring").performClick()
        assertEquals(SettingsEvent.UnknownAppIconFallbackSelected(UnknownAppIconFallback.Ring), events.single())
    }

    @Test
    fun materialSymbolsPresetIsShownWhenGlobalDefaultIsActive() {
        show(
            SettingsPreviewData.iconPacks.copy(
                appearance = AppearanceSettings(materialSymbolsDefault = true),
                selectedIconPacks = emptyList(),
            ),
        )
        composeRule.onNodeWithText("Material Symbols").assertIsDisplayed()
        assertEquals(
            IconSourcePreset.MaterialSymbols,
            selectedIconSourcePreset(emptyList(), themedIcons = false, materialSymbolsDefault = true),
        )
    }
}
