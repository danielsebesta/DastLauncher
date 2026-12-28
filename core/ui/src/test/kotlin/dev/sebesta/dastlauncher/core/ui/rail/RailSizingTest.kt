package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RailSizingTest {
    private val density = Density(1f)
    private val looks = RailLook.LetterRange.map { RailLook(letterSp = it) }

    @Test
    fun `every step draws larger glyphs, the star included`() {
        val heights = looks.map { density.railGlyphHeight(look = it) }

        heights.zipWithNext { smaller, larger -> assertTrue(larger > smaller) }
        assertEquals(15f, RailTokens.StarGlyphSize.value * RailLook(letterSp = 18).glyphScale, 0.001f)
    }

    @Test
    fun `the touch area never narrows and grows with large letters`() {
        assertTrue(looks.all { it.extraTouchWidth >= 0.dp })
        assertEquals(0.dp, RailLook().extraTouchWidth)
        assertEquals(16.dp, RailLook(letterSp = 23).extraTouchWidth)
        assertEquals(16.dp, RailLook(letterSp = 24).extraTouchWidth)
    }

    @Test
    fun `the closest letters do not touch`() {
        looks.forEach { look ->
            val pitch = density.closestRailPitch(look)

            assertTrue("$look at $pitch", density.railGlyphHeight(pitch, look) <= pitch)
        }
    }

    @Test
    fun `on a phone the letters go from tight above the button to the full height`() {
        val window = RailWindow(393f, 852f, 0f, 0f, topInset = 32f, bottomInset = 24f)
        val rails = listOf(0, 50, 100).map { spacing ->
            density.railLayout(window, 28, 48.dp, ThumbSide.Right, RailLook(spacingPercent = spacing)).geometry
        }

        assertTrue(rails[0].top > rails[1].top && rails[1].top > rails[2].top)
        assertEquals(48f, rails[2].top, 0.01f)
        rails.forEach { assertEquals(740f, it.bottom, 0.01f) }
    }
}
