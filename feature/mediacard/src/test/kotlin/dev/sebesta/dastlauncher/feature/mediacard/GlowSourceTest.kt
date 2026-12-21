package dev.sebesta.dastlauncher.feature.mediacard

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asImageBitmap
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GlowSourceTest {
    @Test
    fun `a large cover is shrunk to the glow size before it is blurred, keeping its aspect`() {
        val cover = Bitmap.createBitmap(1200, 600, Bitmap.Config.ARGB_8888).asImageBitmap()

        val source = GlowSource.of(cover)

        assertEquals(GlowSource.LONGEST_SIDE_PX, source.width)
        assertEquals(GlowSource.LONGEST_SIDE_PX / 2, source.height)
    }

    @Test
    fun `a cover already small enough is used as it is`() {
        val cover = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888).asImageBitmap()

        assertSame(cover, GlowSource.of(cover))
    }
}
