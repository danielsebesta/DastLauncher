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
    fun materialSymbolsHasNoDistinctStoredMappingYet() {
        // Selecting Material Symbols writes System defaults; derivation therefore never returns MaterialSymbols.
        assertEquals(
            IconSourcePreset.System,
            selectedIconSourcePreset(selectedPackages = emptyList(), themedIcons = false),
        )
        assertNull(
            IconSourcePreset.entries.firstOrNull {
                it == selectedIconSourcePreset(emptyList(), false) &&
                    it == IconSourcePreset.MaterialSymbols
            },
        )
    }
}
