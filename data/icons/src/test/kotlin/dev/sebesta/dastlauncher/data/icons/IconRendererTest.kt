package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Region
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val SIZE = 60

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class IconRendererTest {
    private fun adaptive() = AdaptiveIconDrawable(ColorDrawable(Color.BLUE), ColorDrawable(Color.RED))

    private fun legacy(width: Int, height: Int) =
        BitmapDrawable(
            null,
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
                eraseColor(Color.GREEN)
            },
        )

    @Test
    fun `an adaptive icon is adaptive and a bitmap is legacy`() {
        assertEquals(AppIconKind.Adaptive, IconRenderer.kindOf(adaptive(), IconStyle.Colour))
        assertEquals(AppIconKind.Legacy, IconRenderer.kindOf(legacy(10, 10), IconStyle.Colour))
    }

    @Test
    fun `an unmasked adaptive icon fills its whole square so the design system can clip it`() {
        val icon = checkNotNull(IconRenderer.render(adaptive(), IconMask.None, IconStyle.Colour, SIZE))
        assertEquals(AppIconKind.Adaptive, icon.kind)
        assertEquals(SIZE, icon.bitmap.width)
        assertEquals(SIZE, icon.bitmap.height)
        listOf(0, SIZE - 1).forEach { x ->
            listOf(0, SIZE - 1).forEach { y ->
                assertNotEquals("corner $x,$y is empty", 0, Color.alpha(icon.bitmap.getPixel(x, y)))
            }
        }
    }

    @Test
    fun `the device mask rounds the corners of an adaptive icon and leaves the middle`() {
        val icon = checkNotNull(IconRenderer.render(adaptive(), IconMask.System, IconStyle.Colour, SIZE))
        assertEquals(0, Color.alpha(icon.bitmap.getPixel(0, 0)))
        assertEquals(Color.RED, icon.bitmap.getPixel(SIZE / 2, SIZE / 2))
    }

    @Test
    fun `the system mask cuts exactly the shape the device gives adaptive icons`() {
        val drawable = adaptive()
        val icon = checkNotNull(IconRenderer.render(drawable, IconMask.System, IconStyle.Colour, SIZE))
        // Once drawn, the drawable's mask is in the pixels of the bounds it was drawn into.
        val region = Region().apply { setPath(drawable.iconMask, Region(0, 0, SIZE, SIZE)) }

        val disagreements = (2 until SIZE - 2 step 4).sumOf { x ->
            (2 until SIZE - 2 step 4).count { y ->
                // Pixels within one step of the edge may go either way; the test is about the shape as a whole.
                val inMask = region.contains(x, y)
                val drawn = Color.alpha(icon.bitmap.getPixel(x, y)) > 0
                inMask != drawn && !nearEdge(region, x, y)
            }
        }

        assertEquals(0, disagreements)
    }

    private fun nearEdge(region: Region, x: Int, y: Int): Boolean = listOf(-2, 2).any { d ->
        region.contains(x + d, y) != region.contains(x, y) || region.contains(x, y + d) != region.contains(x, y)
    }

    @Test
    fun `a legacy icon keeps all its artwork and its proportions`() {
        val icon = checkNotNull(IconRenderer.render(legacy(40, 20), IconMask.System, IconStyle.Colour, SIZE))
        assertEquals(AppIconKind.Legacy, icon.kind)
        // 40 x 20 fits a 60 square as 60 x 30, centred: the bands above and below stay empty.
        assertEquals(Color.GREEN, icon.bitmap.getPixel(0, SIZE / 2))
        assertEquals(Color.GREEN, icon.bitmap.getPixel(SIZE - 1, SIZE / 2))
        assertEquals(0, Color.alpha(icon.bitmap.getPixel(SIZE / 2, 2)))
        assertEquals(0, Color.alpha(icon.bitmap.getPixel(SIZE / 2, SIZE - 3)))
    }

    @Test
    fun `the mask does not cut a legacy icon`() {
        val none = checkNotNull(IconRenderer.render(legacy(20, 20), IconMask.None, IconStyle.Colour, SIZE))
        val system = checkNotNull(IconRenderer.render(legacy(20, 20), IconMask.System, IconStyle.Colour, SIZE))
        assertEquals(Color.GREEN, none.bitmap.getPixel(0, 0))
        assertEquals(Color.GREEN, system.bitmap.getPixel(0, 0))
    }

    @Test
    fun `a drawable with no size is stretched over the square`() {
        val icon = checkNotNull(IconRenderer.render(ColorDrawable(Color.CYAN), IconMask.None, IconStyle.Colour, SIZE))
        assertEquals(Color.CYAN, icon.bitmap.getPixel(0, 0))
        assertEquals(Color.CYAN, icon.bitmap.getPixel(SIZE - 1, SIZE - 1))
    }

    @Test
    @Config(sdk = [29])
    fun `before Android 13 there is no monochrome icon and none is made up`() {
        assertNull(IconRenderer.kindOf(adaptive(), IconStyle.Monochrome))
        assertNull(IconRenderer.render(adaptive(), IconMask.None, IconStyle.Monochrome, SIZE))
    }

    @Test
    @Config(sdk = [33])
    fun `an adaptive icon without a monochrome layer has no monochrome icon`() {
        assertNull(IconRenderer.kindOf(adaptive(), IconStyle.Monochrome))
        assertNull(IconRenderer.kindOf(legacy(10, 10), IconStyle.Monochrome))
    }

    @Test
    @Config(sdk = [33])
    fun `the monochrome layer is drawn alone and fills the square`() {
        val withGlyph =
            AdaptiveIconDrawable(ColorDrawable(Color.BLUE), ColorDrawable(Color.RED), ColorDrawable(Color.BLACK))
        val icon = checkNotNull(IconRenderer.render(withGlyph, IconMask.System, IconStyle.Monochrome, SIZE))
        assertEquals(AppIconKind.Monochrome, icon.kind)
        assertEquals(Color.BLACK, icon.bitmap.getPixel(0, 0))
        assertEquals(Color.BLACK, icon.bitmap.getPixel(SIZE / 2, SIZE / 2))
    }
}
