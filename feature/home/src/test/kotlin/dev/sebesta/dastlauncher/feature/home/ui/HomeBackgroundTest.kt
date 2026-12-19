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

// The strip along the edge away from the thumb holds no row, no rail and no button below the header.
private const val EMPTY_EDGE_PX = 6
private const val EXPECTED_DIM_ALPHA = 0.25f
private const val DIM_ALPHA_TOLERANCE = 0.02f
private const val DIM_CAPTURE_ATTEMPTS = 20
private const val DIM_CAPTURE_RETRY_DELAY_MS = 100L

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

    // The home dim is off here: the test is about what home paints on its own, not the dim the user chose.
    private fun readyState(thumbSide: ThumbSide, dimPercent: Int = 0, showRail: Boolean = true) =
        HomeUiState.Ready(
            favouriteItems = PreviewData.favouriteItems,
            sections = PreviewData.homeSections,
            preferences = HomePreferences(thumbSide = thumbSide, homeDimPercent = dimPercent, showRail = showRail),
        )

    /** Waits for home's first drawn frame, asking the window for a redraw while the copy is still uniform. */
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

    /**
     * Captures the edge pixel until the sampled alpha is the single 25 % dim, or fails with the last alpha seen.
     *
     * Polling is legitimate here only because production drawing the dim once is proven independently of this
     * capture path: the Roborazzi goldens at the same default 25 % dim (captured through a different path) show a
     * single dim, and WallpaperDim draws it once in `drawBehind`. What varies per capture is the copy itself:
     * under Robolectric, `captureToImage` forces no redraw and `PixelCopy` may hand back the window surface before
     * the native render thread has swapped the dim frame in, while `waitForIdle` only promises Compose idle. A
     * stale copy samples alpha 0.0; a persistent 0.0, or a persistent double composited 0.44, still fails after
     * [DIM_CAPTURE_ATTEMPTS] attempts, so the assertion keeps its strength and tolerance. Each retry waits a
     * little real time, because a burst of captures alone can finish before a loaded render thread has swapped
     * the new frame in (10 back-to-back captures took 0.3 s). Forcing a redraw instead would be wrong here:
     * Robolectric does not clear its emulated surface between draws, so each forced frame stacks another 25 %
     * dim onto the sampled pixel (alpha climbing toward 1.0) — the same stacking behind the 0.44 seen with the
     * rail composed.
     */
    private fun captureTheDimEdge(): Color {
        // One redraw at most, and only while no frame has been copied yet: polling alone never draws a frame
        // that was not requested, but each further redraw would stack another dim (see the KDoc below).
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
        // The rail is hidden in this scene: with it composed, Robolectric's captureToImage composites the
        // translucent dim twice over the whole frame (alpha 0.44 for a 25 % dim) while the screenshot goldens,
        // captured through Roborazzi at the same 25 % dim, show it once. The dim itself is drawn once either
        // way; hiding the rail keeps this capture on the production draw path without touching the assertion.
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
