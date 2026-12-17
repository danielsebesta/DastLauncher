package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.Color
import dev.sebesta.dastlauncher.data.settings.IconTweaks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val SIZE = 40
private const val CENTRE = SIZE / 2

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class IconTweakRendererTest {
    private fun plate(background: Int, mark: Int): Bitmap =
        Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888).apply {
            eraseColor(background)
            for (x in CENTRE - 6 until CENTRE + 6) for (y in CENTRE - 6 until CENTRE + 6) setPixel(x, y, mark)
        }

    @Test
    fun `a mark on an opaque plate becomes the glyph and the plate vanishes`() {
        val glyph = IconTweakRenderer.glyphOf(plate(Color.BLUE, Color.WHITE), contrastPercent = 0)

        assertEquals(255, Color.alpha(glyph.getPixel(CENTRE, CENTRE)))
        assertEquals(0, Color.alpha(glyph.getPixel(2, 2)))
    }

    @Test
    fun `a mark on a transparent background keeps its own alpha as the glyph`() {
        val glyph = IconTweakRenderer.glyphOf(plate(Color.TRANSPARENT, Color.BLACK), contrastPercent = 0)

        assertEquals(255, Color.alpha(glyph.getPixel(CENTRE, CENTRE)))
        assertEquals(0, Color.alpha(glyph.getPixel(2, 2)))
    }

    @Test
    fun `the glyph is white so the screen can tint it`() {
        val glyph = IconTweakRenderer.glyphOf(plate(Color.BLUE, Color.YELLOW), contrastPercent = 0)

        assertEquals(Color.WHITE, glyph.getPixel(CENTRE, CENTRE))
    }

    @Test
    fun `a higher contrast drops a faint mark that a lower one keeps`() {
        val faint = plate(Color.rgb(100, 100, 100), Color.rgb(170, 170, 170))

        val soft = IconTweakRenderer.glyphOf(faint, contrastPercent = 0)
        val hard = IconTweakRenderer.glyphOf(faint, contrastPercent = IconTweaks.MAX_CONTRAST_PERCENT)

        assertTrue(Color.alpha(soft.getPixel(CENTRE, CENTRE)) > Color.alpha(hard.getPixel(CENTRE, CENTRE)))
    }

    @Test
    fun `inverting swaps each colour for its opposite`() {
        val inverted = IconTweakRenderer.recolour(plate(Color.GREEN, Color.GREEN), IconTweaks(invert = true))

        assertEquals(Color.MAGENTA, inverted.getPixel(CENTRE, CENTRE))
    }

    @Test
    fun `contrast pushes a light grey lighter and a dark grey darker`() {
        val tweaks = IconTweaks(contrastPercent = IconTweaks.MAX_CONTRAST_PERCENT)

        val light = IconTweakRenderer.recolour(plate(Color.rgb(180, 180, 180), Color.rgb(180, 180, 180)), tweaks)
        val dark = IconTweakRenderer.recolour(plate(Color.rgb(80, 80, 80), Color.rgb(80, 80, 80)), tweaks)

        assertTrue(Color.red(light.getPixel(CENTRE, CENTRE)) > 180)
        assertTrue(Color.red(dark.getPixel(CENTRE, CENTRE)) < 80)
    }

    @Test
    fun `only contrast or inversion change a colour icon`() {
        assertEquals(false, IconTweakRenderer.changesColour(IconTweaks(deriveGlyph = true)))
        assertEquals(true, IconTweakRenderer.changesColour(IconTweaks(contrastPercent = 10)))
        assertEquals(true, IconTweakRenderer.changesColour(IconTweaks(invert = true)))
    }
}
