package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import org.junit.Assert.assertEquals
import org.junit.Test

class LightWaveGeometryTest {
    private val card = Size(width = 300f, height = 100f)

    @Test
    fun `a wave from a button on the end edge reaches the far corner when it finishes`() {
        val origin = Offset(x = 270f, y = 50f)

        assertEquals(LightWaveGeometry.reach(origin, card), LightWaveGeometry.radius(origin, card, 1f), 0.001f)
        assertEquals(kotlin.math.hypot(270f, 50f), LightWaveGeometry.reach(origin, card), 0.001f)
    }

    @Test
    fun `the wave starts at the button and fades out as it spreads`() {
        val origin = Offset(x = 270f, y = 50f)

        assertEquals(0f, LightWaveGeometry.radius(origin, card, 0f), 0f)
        assertEquals(LightWaveGeometry.PEAK_ALPHA, LightWaveGeometry.alpha(0f), 0f)
        assertEquals(0f, LightWaveGeometry.alpha(1f), 0f)
    }
}
