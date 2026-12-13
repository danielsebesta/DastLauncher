package dev.sebesta.dastlauncher.core.designsystem.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AccentPresetTest {
    @Test
    fun theFirstPresetIsBlue() {
        assertEquals(AccentPreset.Blue, AccentPreset.entries.first())
    }

    @Test
    fun thereAreEightPresetsWithEightDifferentSeeds() {
        assertEquals(8, AccentPreset.entries.size)
        assertEquals(8, AccentPreset.entries.map { it.seed }.toSet().size)
    }

    @Test
    fun aPresetIsFoundByItsName() {
        assertEquals(AccentPreset.Teal, AccentPreset.named("Teal"))
    }

    @Test
    fun anUnknownNameFindsNothing() {
        assertNull(AccentPreset.named("Magenta"))
    }
}
