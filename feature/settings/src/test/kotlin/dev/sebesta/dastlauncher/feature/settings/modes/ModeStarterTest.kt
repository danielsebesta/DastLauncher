package dev.sebesta.dastlauncher.feature.settings.modes

import dev.sebesta.dastlauncher.core.model.ModeBackground
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModeStarterTest {
    @Test
    fun detoxStartsGrayOnBlack() {
        val detox = ModeStarter.Detox.draft(id = "1", name = "Detox")

        assertTrue(detox.monochrome)
        assertEquals(ModeBackground.Black, detox.background)
    }

    @Test
    fun theOtherStartersKeepTheColorsAndTheWallpaper() {
        listOf(ModeStarter.Work, ModeStarter.Evening).forEach { starter ->
            val mode = starter.draft(id = "1", name = starter.name)

            assertFalse(mode.monochrome)
            assertEquals(ModeBackground.Wallpaper, mode.background)
        }
    }
}
