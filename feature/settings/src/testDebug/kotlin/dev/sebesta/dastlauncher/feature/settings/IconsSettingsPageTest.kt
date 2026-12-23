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
import dev.sebesta.dastlauncher.feature.settings.ui.IconsSettingsPage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.robolectric.annotation.Config

@Config(qualifiers = "w360dp-h1200dp-xhdpi")
internal class IconsSettingsPageTest : SettingsScreenTestBase() {
    @Before
    fun clearEvents() {
        events.clear()
    }

    private fun showPicker(state: SettingsUiState) {
        composeRule.setContent {
            SettingsPreviewTheme {
                IconsSettingsPage(state = state, onEvent = { events += it })
            }
        }
    }

    @Test
    fun listsPresetsBeforeInstalledPacks() {
        show(SettingsPreviewData.icons)

        composeRule.onNodeWithText("Wallpaper colors").assertIsDisplayed()
        composeRule.onNodeWithText("Simple symbols").assertIsDisplayed()
        composeRule.onNodeWithText("Outline").assertIsDisplayed()
        composeRule.onNodeWithText("Retro").assertIsDisplayed()

        assertEquals(0, composeRule.onAllNodesWithText("System icons").fetchSemanticsNodes().size)
    }

    @Test
    fun presetsAppearBeforeInstalledPacksInOrder() {
        show(SettingsPreviewData.icons)

        val labels = listOf(
            "Wallpaper colors",
            "Simple symbols",
            "Outline",
            "Retro",
        )
        val positions = labels.map { label ->
            composeRule.onNodeWithText(label).fetchSemanticsNode().positionInRoot.y
        }
        assertTrue(positions.zipWithNext().all { (a, b) -> a < b })
    }

    @Test
    fun selectingMaterialYouEmitsThePresetEvent() {
        show(SettingsPreviewData.icons)

        composeRule.onNodeWithText("Wallpaper colors").performClick()

        assertEquals(SettingsEvent.IconSourcePresetSelected(IconSourcePreset.MaterialYou), events.single())
    }

    @Test
    fun selectingAnInstalledPackStillEmitsIconPackSelected() {
        show(SettingsPreviewData.icons)

        composeRule.onNodeWithText("Retro").performClick()

        assertEquals(SettingsEvent.IconPackSelected("org.example.themed"), events.single())
    }

    @Test
    fun failingExternalPackPreviewDoesNotCrashPickerComposition() {
        val state = SettingsPreviewData.icons.copy(
            installedIconPacks = listOf(
                InstalledIconPackOption("org.example.broken", "Broken preview", themed = false),
            ),
        )
        composeRule.setContent {
            SettingsPreviewTheme {
                IconsSettingsPage(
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
    fun materialYouPresetIsShownWithoutAPack() {
        show(
            SettingsPreviewData.icons.copy(
                appearance = AppearanceSettings(),
                selectedIconPacks = emptyList(),
            ),
        )

        composeRule.onNodeWithText("Wallpaper colors").assertIsDisplayed()
        assertEquals(
            IconSourcePreset.MaterialYou,
            selectedIconSourcePreset(emptyList()),
        )
    }

    @Test
    fun unknownAppsChoicesShowForMaterialSymbols() {
        showPicker(
            SettingsPreviewData.icons.copy(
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
        showPicker(SettingsPreviewData.icons)
        assertEquals(0, composeRule.onAllNodesWithText("Unknown apps").fetchSemanticsNodes().size)
    }

    @Test
    fun selectingRingEmitsUnknownAppFallbackEvent() {
        showPicker(
            SettingsPreviewData.icons.copy(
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
            SettingsPreviewData.icons.copy(
                appearance = AppearanceSettings(materialSymbolsDefault = true),
                selectedIconPacks = emptyList(),
            ),
        )
        composeRule.onNodeWithText("Simple symbols").assertIsDisplayed()
        assertEquals(
            IconSourcePreset.MaterialSymbols,
            selectedIconSourcePreset(emptyList(), materialSymbolsDefault = true),
        )
    }
}
