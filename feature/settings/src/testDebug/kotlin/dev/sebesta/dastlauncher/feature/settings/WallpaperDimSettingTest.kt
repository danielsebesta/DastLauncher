package dev.sebesta.dastlauncher.feature.settings

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.testing.awaitFirstFrame
import dev.sebesta.dastlauncher.feature.settings.ui.WALLPAPER_DIM_SAMPLE_TAG
import dev.sebesta.dastlauncher.feature.settings.ui.WallpaperDimSetting
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
internal class WallpaperDimSettingTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val chosen = mutableListOf<Int>()
    private var saved by mutableIntStateOf(0)

    @Test
    fun theSampleDarkensWhileTheSliderIsHeldAndSavesOnRelease() {
        show()
        assertSampleDimmedBy(0f)

        slider().performTouchInput {
            down(center.copy(x = width * 0.06f))
            for (step in 1..10) moveTo(center.copy(x = (width - 1) * (step / 10f)))
        }
        assertSampleDimmedBy(0.8f)
        assertTrue(chosen.isEmpty())

        slider().performTouchInput { up() }
        compose.waitForIdle()
        assertEquals(listOf(80), chosen)
    }

    @Test
    fun theSampleFollowsAValueSavedElsewhere() {
        show()
        assertSampleDimmedBy(0f)

        compose.runOnIdle { saved = 40 }

        assertSampleDimmedBy(0.4f)
    }

    private fun show() {
        compose.setContent {
            DastLauncherTheme(wallpaper = WallpaperHint(listOf(Picture, Picture), supportsDarkText = false)) {
                WallpaperDimSetting(percent = saved, onCommit = chosen::add)
            }
        }
    }

    private fun slider() = compose.onNodeWithContentDescription("Wallpaper dim")

    private fun assertSampleDimmedBy(dim: Float) {
        compose.waitForIdle()
        redraw()
        awaitFirstFrame(waitForIdle = compose::waitForIdle, capture = ::sample, redraw = ::redraw)
        val bitmap = sample()
        val pixel = Color(bitmap.getPixel(bitmap.width / 2, bitmap.height - BARE_EDGE_PX))
        assertEquals(Picture.red * (1f - dim), pixel.red, CHANNEL_TOLERANCE)
        assertEquals(Picture.green * (1f - dim), pixel.green, CHANNEL_TOLERANCE)
        assertEquals(Picture.blue * (1f - dim), pixel.blue, CHANNEL_TOLERANCE)
    }

    private fun sample(): Bitmap = compose.onNodeWithTag(WALLPAPER_DIM_SAMPLE_TAG).captureToImage().asAndroidBitmap()

    private fun redraw() = compose.runOnUiThread { compose.activity.window.decorView.invalidate() }

    private companion object {
        val Picture = Color(0xFF205080)
        const val BARE_EDGE_PX = 8
        const val CHANNEL_TOLERANCE = 0.02f
    }
}
