package dev.sebesta.dastlauncher.feature.home.ui

import android.graphics.drawable.ColorDrawable
import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.testing.awaitFirstFrame
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs

private const val EMPTY_EDGE_PX = 6
private const val EXPECTED_DIM_ALPHA = 0.25f
private const val DIM_ALPHA_TOLERANCE = 0.02f
private const val DIM_CAPTURE_ATTEMPTS = 20
private const val DIM_CAPTURE_RETRY_DELAY_MS = 100L

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomeBackgroundTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun makeTheWindowTransparent() {
        compose.runOnUiThread { compose.activity.window.setBackgroundDrawable(ColorDrawable(0)) }
    }

    private fun readyState(thumbSide: ThumbSide, dimPercent: Int = 0, showRail: Boolean = true) =
        HomeUiState.Ready(
            favouriteItems = PreviewData.favouriteItems,
            sections = PreviewData.homeSections,
            preferences = HomePreferences(thumbSide = thumbSide, homeDimPercent = dimPercent, showRail = showRail),
        )

    private fun awaitHomeFirstFrame(redraw: () -> Unit) =
        awaitFirstFrame(
            waitForIdle = compose::waitForIdle,
            capture = { compose.onRoot().captureToImage().asAndroidBitmap() },
            redraw = redraw,
        )

    private fun invalidateWindow() = compose.runOnUiThread { compose.activity.window.decorView.invalidate() }

    private fun assertWallpaperShowsAlongTheEmptyEdge(thumbSide: ThumbSide) {
        compose.setContent { DastLauncherTheme { HomeScreen(readyState(thumbSide), onEvent = {}) } }
        awaitHomeFirstFrame(::invalidateWindow)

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

    private fun captureTheDimEdge(): Color {
        var redrawRequested = false
        awaitHomeFirstFrame {
            if (!redrawRequested) {
                redrawRequested = true
                invalidateWindow()
            }
        }
        var lastEdge = Color.Transparent
        for (attempt in 1..DIM_CAPTURE_ATTEMPTS) {
            compose.waitForIdle()
            val pixels = compose.onRoot().captureToImage().toPixelMap()
            lastEdge = pixels[1, pixels.height / 2]
            if (abs(lastEdge.alpha - EXPECTED_DIM_ALPHA) <= DIM_ALPHA_TOLERANCE) return lastEdge
            if (attempt < DIM_CAPTURE_ATTEMPTS) Thread.sleep(DIM_CAPTURE_RETRY_DELAY_MS)
        }
        assertEquals(
            "wallpaper dim alpha after $DIM_CAPTURE_ATTEMPTS capture attempts",
            EXPECTED_DIM_ALPHA,
            lastEdge.alpha,
            DIM_ALPHA_TOLERANCE,
        )
        return lastEdge
    }

    @Test
    fun `the home dim lays a translucent black over the wallpaper`() {
        compose.setContent {
            DastLauncherTheme { HomeScreen(readyState(ThumbSide.Right, dimPercent = 25, showRail = false), {}) }
        }

        val edge = captureTheDimEdge()

        assertEquals(EXPECTED_DIM_ALPHA, edge.alpha, DIM_ALPHA_TOLERANCE)
        assertEquals(0f, edge.red, 0.01f)
    }

    @Test
    fun `an unavailable home is transparent too`() {
        compose.setContent { DastLauncherTheme { HomeScreen(HomeUiState.Unavailable, onEvent = {}) } }
        awaitHomeFirstFrame(::invalidateWindow)

        val pixels = compose.onRoot().captureToImage().toPixelMap()

        assertEquals(0f, pixels[0, 0].alpha, 0f)
        assertEquals(0f, pixels[pixels.width - 1, pixels.height - 1].alpha, 0f)
    }
}
