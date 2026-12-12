package dev.sebesta.dastlauncher.feature.home.ui

import android.graphics.drawable.ColorDrawable
import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// The strip along the edge away from the thumb holds no row, no rail and no button below the header.
private const val EMPTY_EDGE_PX = 6

/** Home is drawn over the wallpaper, so nothing at its root may paint an opaque background. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomeBackgroundTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** The test activity has an opaque window background of its own; a launcher window has none. */
    @Before
    fun makeTheWindowTransparent() {
        compose.runOnUiThread { compose.activity.window.setBackgroundDrawable(ColorDrawable(0)) }
    }

    private fun readyState(thumbSide: ThumbSide) = HomeUiState.Ready(
        favouriteItems = PreviewData.favouriteItems,
        sections = PreviewData.sections,
        preferences = HomePreferences(thumbSide = thumbSide),
    )

    private fun assertWallpaperShowsAlongTheEmptyEdge(thumbSide: ThumbSide) {
        compose.setContent { DastLauncherTheme { HomeScreen(readyState(thumbSide), onEvent = {}) } }
        compose.waitForIdle()

        val pixels = compose.onRoot().captureToImage().toPixelMap()
        val x = if (thumbSide ==
            ThumbSide.Right
        ) {
            0 until EMPTY_EDGE_PX
        } else {
            pixels.width - EMPTY_EDGE_PX until pixels.width
        }
        val drawn = (pixels.height / 3 until pixels.height).sumOf { y -> x.count { pixels[it, y].alpha > 0f } }

        assertEquals("pixels painted along the empty edge of home", 0, drawn)
    }

    @Test
    fun `home leaves the empty edge transparent with the thumb on the right`() {
        assertWallpaperShowsAlongTheEmptyEdge(ThumbSide.Right)
    }

    @Test
    fun `home leaves the empty edge transparent with the thumb on the left`() {
        assertWallpaperShowsAlongTheEmptyEdge(ThumbSide.Left)
    }

    @Test
    fun `an unavailable home is transparent too`() {
        compose.setContent { DastLauncherTheme { HomeScreen(HomeUiState.Unavailable, onEvent = {}) } }
        compose.waitForIdle()

        val pixels = compose.onRoot().captureToImage().toPixelMap()

        assertEquals(0f, pixels[0, 0].alpha, 0f)
        assertEquals(0f, pixels[pixels.width - 1, pixels.height - 1].alpha, 0f)
    }
}
