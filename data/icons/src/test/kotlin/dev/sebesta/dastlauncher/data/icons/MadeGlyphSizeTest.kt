package dev.sebesta.dastlauncher.data.icons

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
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
        const val CELLS = 12
        const val MAX_CELL_DIFFERENCE = 0.12f
    }
}
