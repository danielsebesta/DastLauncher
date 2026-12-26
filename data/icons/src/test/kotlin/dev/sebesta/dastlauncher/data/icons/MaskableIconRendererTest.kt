package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MaskableIconRendererTest {
    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    @Test
    fun `a maskable bitmap fills the whole square without transparent corners`() {
        val source = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.RED) }
        val rendered = MaskableIconRenderer.render(BitmapDrawable(context.resources, source), 32)

        assertNotNull(rendered)
        assertEquals(32, rendered!!.width)
        assertEquals(32, rendered.height)
        assertEquals(Color.RED, rendered.getPixel(0, 0))
        assertEquals(Color.RED, rendered.getPixel(31, 31))
    }

    @Test
    fun `an adaptive source is drawn full bleed before the launcher masks it`() {
        val adaptive = AdaptiveIconDrawable(ColorDrawable(Color.RED), ColorDrawable(Color.BLUE))
        val rendered = MaskableIconRenderer.render(adaptive, 64)

        assertNotNull(rendered)
        assertEquals(64, rendered!!.width)
        assertTrue(Color.alpha(rendered.getPixel(0, 0)) == 255)
        assertEquals(Color.BLUE, rendered.getPixel(0, 0))
        assertEquals(Color.BLUE, rendered.getPixel(32, 32))
    }

    @Test
    fun `a zero size never allocates an icon`() {
        assertEquals(null, MaskableIconRenderer.render(ColorDrawable(Color.RED), 0))
    }
}
