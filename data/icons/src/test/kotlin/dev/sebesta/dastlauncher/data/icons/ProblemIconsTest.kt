package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.innerDiameterFraction
import dev.sebesta.dastlauncher.core.model.AppEntryId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.hypot

private const val SIZE = 144
private const val CANVAS = 192

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ProblemIconsTest {
    private val platform = FakeIconPlatform()
    private val entry = AppEntryId("com.example.app", "Main", 0L)

    private fun drawn(size: Int = CANVAS, draw: Canvas.() -> Unit): Drawable =
        BitmapDrawable(null, Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888).also { Canvas(it).draw() })

    private fun fill(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }

    private fun stroke(width: Float) = fill(Color.WHITE).apply {
        style = Paint.Style.STROKE
        strokeWidth = width
    }

    private fun gradient(from: Int, to: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(0f, 0f, CANVAS.toFloat(), CANVAS.toFloat(), from, to, Shader.TileMode.CLAMP)
    }

    private fun Canvas.cross(from: Float, to: Float) {
        drawLine(from, from, to, to, stroke(width = 24f))
        drawLine(to, from, from, to, stroke(width = 12f))
    }

    private fun inkOf(icon: Drawable, shape: AppIconShape = AppIconShape.SoftBurst): Ink {
        platform.icons[entry] = { icon }
        val request = IconRequest(entry, IconMask.None, IconStyle.Monochrome, SIZE, appIconShape = shape)
        val bitmap = checkNotNull(IconPipeline(platform).render(request)).bitmap
        val inked = (0 until SIZE * SIZE).filter { Color.alpha(bitmap.getPixel(it % SIZE, it / SIZE)) > INKED }
        return Ink(inked, shape)
    }

    private class Ink(private val inked: List<Int>, private val shape: AppIconShape) {
        private val left = inked.minOf { it % SIZE }
        private val right = inked.maxOf { it % SIZE } + 1
        private val top = inked.minOf { it / SIZE }
        private val bottom = inked.maxOf { it / SIZE } + 1
        val share = maxOf(right - left, bottom - top) / SIZE.toFloat()
        val coverage = inked.size.toFloat() / ((right - left) * (bottom - top))

        fun assertCentredInside() {
            assertEquals("horizontal centre", SIZE / 2f, (left + right) / 2f, 1f)
            assertEquals("vertical centre", SIZE / 2f, (top + bottom) / 2f, 1f)
            val radius = SIZE * shape.innerDiameterFraction() / 2f
            val cut = inked.count { hypot(it % SIZE + 0.5f - SIZE / 2f, it / SIZE + 0.5f - SIZE / 2f) > radius }
            assertEquals("pixels in the notches", 0, cut)
            assertTrue("share $share", share in 0.42f..0.61f)
        }
    }

    @Test
    fun `text left in the corner of a removed key is centred`() {
        val key = drawn {
            drawRoundRect(4f, 4f, 188f, 188f, 24f, 24f, gradient(0xFFF5F5F5.toInt(), 0xFFBDBDBD.toInt()))
            drawRect(24f, 30f, 44f, 80f, fill(Color.BLACK))
            drawRect(54f, 30f, 74f, 80f, fill(Color.BLACK))
            drawRect(84f, 30f, 104f, 80f, fill(Color.BLACK))
        }

        inkOf(key).assertCentredInside()
    }

    @Test
    fun `edge to edge logos keep out of the notches`() {
        val legacy = drawn {
            drawColor(Color.BLACK)
            cross(from = 6f, to = 186f)
        }
        val foreground = drawn(size = 216) { cross(from = 20f, to = 196f) }

        AppIconShape.entries.filter { it.innerDiameterFraction() < 1f }.forEach { shape ->
            inkOf(legacy, shape).assertCentredInside()
            inkOf(AdaptiveIconDrawable(ColorDrawable(Color.BLACK), foreground), shape).assertCentredInside()
        }
    }

    @Test
    fun `an oversized native layer is held back and a well made one keeps its size`() {
        fun native(from: Float, to: Float) = AdaptiveIconDrawable(
            ColorDrawable(Color.WHITE),
            ColorDrawable(Color.RED),
            drawn(size = 216) { drawCircle(108f, 108f, (to - from) / 2f, stroke(width = 14f)) },
        )

        inkOf(native(from = 4f, to = 212f)).assertCentredInside()
        val wellMade = inkOf(native(from = 70f, to = 146f))
        wellMade.assertCentredInside()
        assertTrue("share ${wellMade.share}", wellMade.share >= 0.55f)
    }

    @Test
    fun `a dense square is drawn smaller than a thin ring`() {
        val dense = inkOf(
            AdaptiveIconDrawable(
                ColorDrawable(Color.WHITE),
                drawn(size = 216) { drawRoundRect(50f, 50f, 166f, 166f, 40f, 40f, fill(Color.BLUE)) },
            ),
            AppIconShape.Circle,
        )
        val thin = inkOf(
            drawn {
                drawColor(Color.BLACK)
                drawCircle(96f, 96f, 80f, stroke(width = 12f))
            },
            AppIconShape.Circle,
        )

        assertTrue("dense ${dense.share} thin ${thin.share}", dense.share < thin.share)
    }

    @Test
    fun `a gradient plate leaves no haze and closed letters keep their holes`() {
        val camera = inkOf(
            drawn {
                drawRoundRect(0f, 0f, 192f, 192f, 40f, 40f, gradient(0xFFFF4081.toInt(), 0xFFFF9100.toInt()))
                drawRoundRect(40f, 40f, 152f, 152f, 28f, 28f, stroke(width = 14f))
            },
        )

        camera.assertCentredInside()
        assertTrue("coverage ${camera.coverage}", camera.coverage < 0.6f)
    }

    @Test
    fun `art over the whole icon does not end as two dots`() {
        val animal = inkOf(
            drawn {
                drawColor(0xFF5D4037.toInt())
                drawOval(4f, 10f, 188f, 192f, fill(0xFFF5F0E6.toInt()))
                drawCircle(66f, 96f, 12f, fill(Color.BLACK))
                drawCircle(126f, 96f, 12f, fill(Color.BLACK))
            },
        )

        animal.assertCentredInside()
        assertTrue("coverage ${animal.coverage}", animal.coverage > 0.3f)
    }

    private companion object {
        const val INKED = 64
    }
}
