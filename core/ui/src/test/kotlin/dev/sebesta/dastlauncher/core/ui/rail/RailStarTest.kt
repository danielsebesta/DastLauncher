package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RailStarTest {
    @Test
    fun theStarIsAnOutlineWithAnEmptyMiddle() {
        val picture = ImageBitmap(SIDE, SIDE)
        val size = Size(SIDE.toFloat(), SIDE.toFloat())
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(picture), size) {
            drawStarGlyph(size.center, SIDE * 0.8f, Color.White, alpha = 1f)
        }
        val pixels = picture.toPixelMap()

        assertEquals(0f, pixels[SIDE / 2, SIDE / 2].alpha, 0f)
        assertTrue((0 until SIDE).any { pixels[SIDE / 2, it].alpha == 1f })
    }

    @Test
    fun theStarSitsInTheMiddleOfItsBox() {
        val picture = ImageBitmap(SIDE, SIDE)
        val size = Size(SIDE.toFloat(), SIDE.toFloat())
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(picture), size) {
            drawStarGlyph(size.center, SIDE * 0.6f, Color.White, alpha = 1f)
        }
        val pixels = picture.toPixelMap()
        val drawn = (0 until SIDE).filter { row -> (0 until SIDE).any { pixels[it, row].alpha > 0.5f } }

        assertEquals(drawn.first().toFloat(), (SIDE - 1 - drawn.last()).toFloat(), 2f)
    }

    private companion object {
        const val SIDE = 96
    }
}
