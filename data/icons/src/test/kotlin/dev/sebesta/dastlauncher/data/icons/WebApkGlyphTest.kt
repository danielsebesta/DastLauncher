package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
import dev.sebesta.dastlauncher.core.model.AppEntryId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val SIZE = 192
private const val GRID = 48
private const val LIT_ALPHA = 128
private const val LEAST_OVERLAP = 0.8f
private const val LEAST_HOLES_KEPT = 0.2f

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WebApkGlyphTest {
    private val platform = FakeIconPlatform()
    private val entry = AppEntryId("org.chromium.webapk.weather", "org.chromium.webapk.Main", 0L)

    @Test
    fun `a web app without a monochrome layer gets a glyph close to the one its site declares`() {
        platform.icons[entry] = {
            AdaptiveIconDrawable(ColorDrawable(Color.WHITE), BitmapDrawable(null, image("maskable")))
        }

        val request = IconRequest(entry, IconMask.None, IconStyle.Monochrome, sizePx = SIZE)
        val rendered = checkNotNull(IconPipeline(platform).render(request))

        assertEquals(AppIconKind.Monochrome, rendered.kind)
        val derived = shape(rendered.bitmap)
        val declared = shape(image("monochrome"))
        val shared = derived.indices.count { derived[it] && declared[it] }
        val either = derived.indices.count { derived[it] || declared[it] }
        val overlap = shared.toFloat() / either
        assertTrue("overlap $overlap", overlap > LEAST_OVERLAP)
        val holes = holes(declared)
        val kept = holes.count { !derived[it] }.toFloat() / holes.size
        assertTrue("face kept $kept of ${holes.size}", kept > LEAST_HOLES_KEPT)
    }

    private fun image(purpose: String): Bitmap =
        checkNotNull(javaClass.getResourceAsStream("/webapk/smirkpocasi-$purpose.png")).use {
            checkNotNull(BitmapFactory.decodeStream(it))
        }

    private fun holes(shape: BooleanArray): List<Int> {
        val outside = BooleanArray(shape.size)
        val open = ArrayDeque(shape.indices.filter { onEdge(it) && !shape[it] })
        while (open.isNotEmpty()) {
            val cell = open.removeLast()
            if (outside[cell]) continue
            outside[cell] = true
            neighbours(cell).filter { !shape[it] && !outside[it] }.forEach(open::add)
        }
        return shape.indices.filter { !shape[it] && !outside[it] }
    }

    private fun onEdge(cell: Int): Boolean =
        cell < GRID || cell >= GRID * (GRID - 1) || cell % GRID == 0 || cell % GRID == GRID - 1

    private fun neighbours(cell: Int): List<Int> = listOfNotNull(
        (cell - GRID).takeIf { it >= 0 },
        (cell + GRID).takeIf { it < GRID * GRID },
        (cell - 1).takeIf { cell % GRID > 0 },
        (cell + 1).takeIf { cell % GRID < GRID - 1 },
    )

    private fun shape(bitmap: Bitmap): BooleanArray {
        val lit = (0 until bitmap.width * bitmap.height)
            .filter { Color.alpha(bitmap.getPixel(it % bitmap.width, it / bitmap.width)) > LIT_ALPHA }
        val left = lit.minOf { it % bitmap.width }
        val top = lit.minOf { it / bitmap.width }
        val width = lit.maxOf { it % bitmap.width } - left + 1
        val height = lit.maxOf { it / bitmap.width } - top + 1
        return BooleanArray(GRID * GRID) {
            val x = left + it % GRID * width / GRID
            val y = top + it / GRID * height / GRID
            Color.alpha(bitmap.getPixel(x, y)) > LIT_ALPHA
        }
    }
}
