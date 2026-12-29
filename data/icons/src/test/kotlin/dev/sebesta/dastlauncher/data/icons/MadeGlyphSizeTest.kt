package dev.sebesta.dastlauncher.data.icons

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.settings.IconTweaks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs
import kotlin.math.hypot

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MadeGlyphSizeTest {
    private val platform = FakeIconPlatform()
    private val pipeline = IconPipeline(platform)
    private val id = AppEntryId("com.example.keyboard", "com.example.keyboard.Main", 0L)

    @Test
    fun `a glyph made of an icon has the same shape at every size`() {
        platform.icons[id] = { keyWithAHighlight() }

        listOf(IconTweaks(), IconTweaks(invert = true)).forEach { tweaks ->
            pipeline.setTweaks(tweaks)
            assertSameShape { sizePx -> checkNotNull(pipeline.render(request(sizePx))).bitmap }
        }
    }

    @Test
    fun `a themed shortcut picture has the same shape at every size`() {
        assertSameShape { sizePx ->
            checkNotNull(ThemedIconGlyph.of(keyWithAHighlight(), sizePx, AppIconShape.SoftBurst, IconTweaks()))
        }
    }

    @Test
    fun `an app's own symbol is kept or replaced alike at every size`() {
        val holes = (380..460 step 4).map { it / 1000f }
        val verdicts = holes.map { hole ->
            val plate = AppEntryId("com.example.plate$hole", "Main", 0L)
            platform.icons[plate] = { iconWithANearlySolidSymbol(hole) }
            SIZES.map { sizePx ->
                val glyph = checkNotNull(pipeline.render(request(sizePx).copy(id = plate))).bitmap
                Color.alpha(glyph.getPixel(sizePx * 3 / 10, sizePx * 3 / 10)) > 127
            }
        }

        assertEquals(setOf(true, false), verdicts.map { it.first() }.toSet())
        holes.zip(verdicts).forEach { (hole, kept) -> assertEquals("hole $hole", 1, kept.toSet().size) }
    }

    @Test
    fun `an app's own symbol that draws nothing when small still shows at every size`() {
        platform.icons[id] = {
            AdaptiveIconDrawable(
                ColorDrawable(Color.WHITE),
                drawing { canvas, side, paint -> canvas.drawCircle(side / 2, side / 2, side * 0.2f, paint) },
                drawing { canvas, side, paint ->
                    if (side >= SMALLEST_DRAWN_PX) canvas.drawCircle(side / 2, side / 2, side * 0.25f, paint)
                },
            )
        }

        assertSameShape { sizePx -> checkNotNull(pipeline.render(request(sizePx))).bitmap }
        assertTrue(coverageOf(checkNotNull(pipeline.render(request(SIZES.min()))).bitmap).any { it > 0.5f })
    }

    private fun iconWithANearlySolidSymbol(hole: Float) = AdaptiveIconDrawable(
        ColorDrawable(Color.WHITE),
        drawing { canvas, side, paint -> canvas.drawCircle(side / 2, side / 2, side * 0.2f, paint) },
        drawing { canvas, side, paint ->
            val symbol = Path().apply {
                fillType = Path.FillType.EVEN_ODD
                addRect(side * 0.3f, side * 0.3f, side * 0.7f, side * 0.7f, Path.Direction.CW)
                val reach = side * 0.4f * hole / 2
                addRect(side / 2 - reach, side / 2 - reach, side / 2 + reach, side / 2 + reach, Path.Direction.CW)
            }
            canvas.drawPath(symbol, paint)
        },
    )

    private fun drawing(draw: (Canvas, Float, Paint) -> Unit): Drawable = object : Drawable() {
        private val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }

        override fun draw(canvas: Canvas) {
            canvas.save()
            canvas.translate(bounds.left.toFloat(), bounds.top.toFloat())
            draw(canvas, bounds.width().toFloat(), ink)
            canvas.restore()
        }

        override fun setAlpha(alpha: Int) = Unit

        override fun setColorFilter(colorFilter: ColorFilter?) = Unit

        @Deprecated("Deprecated in Java")
        override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
    }

    private fun request(sizePx: Int) =
        IconRequest(id, IconMask.None, IconStyle.Monochrome, sizePx, appIconShape = AppIconShape.SoftBurst)

    private fun assertSameShape(glyphAt: (Int) -> Bitmap) {
        val expected = coverageOf(glyphAt(SIZES.first()))
        SIZES.forEach { sizePx ->
            val glyph = glyphAt(sizePx)
            assertEquals(sizePx, glyph.width)
            val difference = coverageOf(glyph).zip(expected) { shown, wanted -> abs(shown - wanted) }.max()
            assertTrue("a cell differs by $difference at $sizePx px", difference < MAX_CELL_DIFFERENCE)
        }
    }

    private fun coverageOf(glyph: Bitmap): List<Float> = List(CELLS * CELLS) { cell ->
        val columns = cellRange(cell % CELLS, glyph.width)
        val rows = cellRange(cell / CELLS, glyph.height)
        rows.flatMap { y -> columns.map { x -> Color.alpha(glyph.getPixel(x, y)) / 255f } }.average().toFloat()
    }

    private fun cellRange(cell: Int, sizePx: Int) = cell * sizePx / CELLS until (cell + 1) * sizePx / CELLS

    @Suppress("DEPRECATION")
    private fun keyWithAHighlight(): Drawable {
        val pixels = IntArray(ICON_PX * ICON_PX) { index ->
            val x = index % ICON_PX
            val y = index / ICON_PX
            if (isLetter(x, y)) Color.rgb(30, 30, 30) else highlight(x, y)
        }
        return BitmapDrawable(
            Resources.getSystem(),
            Bitmap.createBitmap(pixels, ICON_PX, ICON_PX, Bitmap.Config.ARGB_8888),
        )
    }

    private fun highlight(x: Int, y: Int): Int {
        val distance = hypot(x - ICON_PX * 0.5f, y - ICON_PX * 0.38f) / (ICON_PX * 0.55f)
        val light = (150 + 60 * (1 - distance)).coerceIn(0f, 255f)
        return Color.rgb(light.toInt(), (light * 0.97f).toInt(), (light * 0.94f).toInt())
    }

    private fun isLetter(x: Int, y: Int): Boolean = listOf(40, 86, 130).any { left ->
        y in 100..150 && (x in left..left + 9 || (x in left..left + 28 && (y <= 108 || y >= 142)))
    }

    private companion object {
        val SIZES = listOf(120, 80, 96, 105, 112, 124, 132, 144, 168, 192, 264)
        const val ICON_PX = 192
        const val SMALLEST_DRAWN_PX = 180
        const val CELLS = 12
        const val MAX_CELL_DIFFERENCE = 0.12f
    }
}
