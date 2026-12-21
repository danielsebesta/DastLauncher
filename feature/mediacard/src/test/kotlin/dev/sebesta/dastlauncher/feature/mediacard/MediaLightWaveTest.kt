package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertEquals
import org.junit.Test

class MediaLightWaveTest {
    @Test
    fun `each press starts a wave from the centre of the pressed button`() {
        val wave = MediaLightWave()

        wave.startAt(Offset(320f, 40f))
        wave.startAt(Offset(380f, 40f))

        assertEquals(Offset(380f, 40f), wave.originInRoot)
        assertEquals(2, wave.pulses)
    }

    @Test
    fun `a button that was never laid out starts no wave`() {
        val wave = MediaLightWave()

        wave.startAt(Offset.Unspecified)

        assertEquals(0, wave.pulses)
    }
}
