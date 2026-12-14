package dev.sebesta.dastlauncher.feature.settings

import dev.sebesta.dastlauncher.data.icons.preset.IconSourcePreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IconPackPickerSelectionTest {
    @Test
    fun emptyPacksAndThemedOffSelectSystem() {
        assertEquals(
            IconSourcePreset.System,
            selectedIconSourcePreset(selectedPackages = emptyList(), themedIcons = false),
        )
    }

    @Test
    fun emptyPacksAndThemedOnSelectMaterialYou() {
        assertEquals(
            IconSourcePreset.MaterialYou,
            selectedIconSourcePreset(selectedPackages = emptyList(), themedIcons = true),
        )
    }

    @Test
    fun aStoredPackSelectsNoPreset() {
        assertNull(selectedIconSourcePreset(selectedPackages = listOf("org.example.pack"), themedIcons = true))
        assertNull(selectedIconSourcePreset(selectedPackages = listOf("org.example.pack"), themedIcons = false))
    }

    @Test
    fun materialSymbolsHasDistinctSelection() {
        assertEquals(
            IconSourcePreset.MaterialSymbols,
            selectedIconSourcePreset(emptyList(), themedIcons = false, materialSymbolsDefault = true),
        )
    }
}
