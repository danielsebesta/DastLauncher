package dev.sebesta.dastlauncher.theme

import androidx.compose.ui.graphics.Color
import dev.sebesta.dastlauncher.core.designsystem.theme.AccentPreset
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.data.settings.AccentSource
import org.junit.Assert.assertEquals
import org.junit.Test

class AccentSourceTest {
    @Test
    fun theWallpaperSourceReadsTheWallpaper() {
        assertEquals(ColorSource.Wallpaper, AccentSource.Wallpaper.toColorSource())
    }

    @Test
    fun aPresetIsItsSeed() {
        assertEquals(ColorSource.Seed(AccentPreset.Teal.seed), AccentSource.Preset("Teal").toColorSource())
    }

    @Test
    fun aPresetThisVersionDoesNotKnowIsTheFirstPreset() {
        assertEquals(ColorSource.Seed(AccentPreset.Blue.seed), AccentSource.Preset("Magenta").toColorSource())
    }

    @Test
    fun aCustomColourIsItsOwnSeed() {
        assertEquals(
            ColorSource.Seed(Color(0xFF1E88E5)),
            AccentSource.Custom(0xFF1E88E5.toInt()).toColorSource(),
        )
    }
}
