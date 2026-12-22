package dev.sebesta.dastlauncher.feature.settings

import dev.sebesta.dastlauncher.data.icons.preset.IconSourcePreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IconPackPickerSelectionTest {
    @Test
    fun withoutAPackMaterialYouIsSelected() {
        assertEquals(IconSourcePreset.MaterialYou, selectedIconSourcePreset(selectedPackages = emptyList()))
    }

    @Test
    fun aStoredPackSelectsNoPreset() {
        assertNull(selectedIconSourcePreset(selectedPackages = listOf("org.example.pack")))
    }

    @Test
    fun materialSymbolsHasDistinctSelection() {
        assertEquals(
            IconSourcePreset.MaterialSymbols,
            selectedIconSourcePreset(emptyList(), materialSymbolsDefault = true),
        )
    }
}
