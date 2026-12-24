package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.data.settings.IconTweaks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ShortcutPictureTest {
    private val maskable = AdaptiveIconDrawable(ColorDrawable(Color.BLUE), ColorDrawable(Color.RED))

    private fun favicon(width: Int, height: Int) = BitmapDrawable(
        null,
        Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.GREEN) },
    )

    private fun logoOnWhite() = BitmapDrawable(
        null,
        Bitmap.createBitmap(192, 192, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.WHITE)
            Canvas(this).drawRect(60f, 60f, 132f, 132f, Paint().apply { color = Color.BLUE })
        },
    )

    private fun picture(
        drawable: Drawable,
        shape: AppIconShape = AppIconShape.SoftBurst,
        tweaks: IconTweaks = IconTweaks(),
        ownColours: Boolean = true,
    ) = ShortcutPicture.of(drawable, SIZE, shape, tweaks, ownColours)

    @Test
    fun aMaskableWebIconFillsTheChosenShapeWithoutASecondPlate() {
        val picture = checkNotNull(picture(maskable))

        assertFalse(picture.needsPlate)
        assertFalse(picture.themed)
        assertEquals("the corner is cut by the shape", 0, Color.alpha(picture.bitmap.getPixel(0, 0)))
        assertEquals(255, Color.alpha(picture.bitmap.getPixel(SIZE / 2, SIZE / 2)))
    }

    @Test
    fun aPlainFaviconStaysWholeOnAPlate() {
        listOf(48 to 48, 192 to 192, 200 to 100).forEach { (width, height) ->
            val picture = checkNotNull(picture(favicon(width, height)))

            assertTrue(picture.needsPlate)
            val shown = (0 until SIZE).count { Color.alpha(picture.bitmap.getPixel(it, SIZE / 2)) > 0 }
            val tall = (0 until SIZE).count { Color.alpha(picture.bitmap.getPixel(SIZE / 2, it)) > 0 }
            assertEquals(width.toFloat() / height, shown.toFloat() / tall, 0.15f)
        }
    }

    @Test
    fun inTheThemedLookAWebIconIsAGlyphLikeAnyApp() {
        val picture = checkNotNull(picture(logoOnWhite(), ownColours = false))

        assertTrue(picture.themed)
        assertFalse(picture.needsPlate)
    }

    @Test
    fun invertedIconsInvertWebIconsToo() {
        val inverted = checkNotNull(picture(favicon(192, 192), tweaks = IconTweaks(invert = true)))

        assertEquals(Color.MAGENTA, inverted.bitmap.getPixel(SIZE / 2, SIZE / 2))
    }

    @Test
    fun nothingIsDrawnWithoutASize() {
        assertNull(ShortcutPicture.of(maskable, 0, AppIconShape.System, IconTweaks(), ownColours = true))
    }

    private companion object {
        const val SIZE = 96
    }
}
