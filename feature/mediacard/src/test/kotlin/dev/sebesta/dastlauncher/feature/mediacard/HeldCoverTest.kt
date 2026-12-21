package dev.sebesta.dastlauncher.feature.mediacard

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.createBitmap
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HeldCoverTest {
    private fun cover(color: Int): ImageBitmap =
        createBitmap(4, 4, Bitmap.Config.ARGB_8888).apply { eraseColor(color) }.asImageBitmap()

    @Test
    fun `the old cover stays until the art of the next track arrives`() = runTest {
        val red = cover(Color.RED)
        val blue = cover(Color.BLUE)
        val held = HeldCover("a", red)

        val waiting = launch { held.follow("b", null) }
        advanceTimeBy(COVER_WAIT_MS - 1)
        assertSame(red, held.shown.art)
        waiting.cancel()
        held.follow("b", blue)

        assertSame(blue, held.shown.art)
        assertEquals(1, held.shown.generation)
    }

    @Test
    fun `a track without art gives up the old cover after the wait`() = runTest {
        val held = HeldCover("a", cover(Color.RED))

        launch { held.follow("b", null) }
        advanceTimeBy(COVER_WAIT_MS)
        runCurrent()

        assertNull(held.shown.art)
    }

    @Test
    fun `the same picture sent again does not start another reveal`() = runTest {
        val red = cover(Color.RED)
        val held = HeldCover("a", red)

        held.follow("a", cover(Color.RED))

        assertSame(red, held.shown.art)
        assertEquals(0, held.shown.generation)
    }

    @Test
    fun `late art of the same track is revealed`() = runTest {
        val held = HeldCover("a", cover(Color.RED))

        held.follow("b", cover(Color.RED))
        held.follow("b", cover(Color.BLUE))

        assertEquals(1, held.shown.generation)
        assertEquals("b", held.shown.trackKey)
    }
}
