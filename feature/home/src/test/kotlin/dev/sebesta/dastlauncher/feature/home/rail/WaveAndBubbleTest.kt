package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.feature.home.data.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

class WaveAndBubbleTest {
    private val reach = WaveReach(base = 20f, deadZone = 24f, cap = 56f)

    @Test
    fun theWavePeaksAtTheFingerIsSymmetricAndFadesAway() {
        val pitch = 20f

        assertEquals(1f, RailWave.weight(0f, pitch), 0f)
        assertEquals(RailWave.weight(30f, pitch), RailWave.weight(-30f, pitch), 0f)
        assertTrue(RailWave.weight(20f, pitch) > RailWave.weight(40f, pitch))
        assertTrue(RailWave.weight(5 * pitch, pitch) < 0.01f)
    }

    @Test
    fun opacityGoesFromTheRestValueToFull() {
        assertEquals(RailWave.REST_OPACITY, RailWave.opacity(0f), 0f)
        assertEquals(1f, RailWave.opacity(1f), 0f)
    }

    @Test
    fun theReachGrowsWithTheDistanceFromTheEdgeAndIsCapped() {
        assertEquals(20f, reach.at(0f), 0f)
        assertEquals(20f, reach.at(24f), 0f)
        assertEquals(30f, reach.at(49f), 0.001f)
        assertEquals(56f, reach.at(10_000f), 0f)
    }

    private fun layout(side: ThumbSide) = RailLayout.compute(
        windowWidth = 360f,
        usableHeight = 700f,
        columnBottom = 684f,
        entryCount = 27,
        stripWidth = 48f,
        minPitch = 14f,
        maxPitch = 26f,
        thumbSide = side,
    )

    private fun place(fingerY: Float, layout: RailLayout, waveReach: Float) =
        BubbleLayout.place(fingerY, diameter = 56f, gap = 16f, lift = 48f, waveReach = waveReach, layout = layout)

    @Test
    fun theBubbleStaysInsideTheWindowAndTheRailSpanAtBothEndsOnBothSides() {
        val diameter = 56f
        ThumbSide.entries.forEach { side ->
            val layout = layout(side)
            val top = layout.geometry.top
            val bottom = layout.geometry.bottom
            listOf(top - 200f, top, bottom, bottom + 200f)
                .forEach { y ->
                    val bubble = place(y, layout, waveReach = 56f)

                    assertTrue(bubble.centerX - diameter / 2 >= 0f)
                    assertTrue(bubble.centerX + diameter / 2 <= 360f)
                    assertTrue(bubble.centerY - diameter / 2 >= layout.geometry.top)
                    assertTrue(bubble.centerY + diameter / 2 <= layout.geometry.bottom)
                }
        }
    }

    @Test
    fun theBubbleNeverOverlapsAFingerSizedCircleOnTheStrip() {
        val diameter = 56f
        ThumbSide.entries.forEach { side ->
            val layout = layout(side)
            val fingerRadius = 24f
            val strip = layout.strip
            val fingerXs = listOf(strip.left + 1f, (strip.left + strip.right) / 2, strip.right - 1f)
            for (y in (layout.geometry.top.toInt()..layout.geometry.bottom.toInt() step 10)) {
                val bubble = place(y.toFloat(), layout, waveReach = 20f)
                fingerXs.forEach { x ->
                    val distance = hypot(bubble.centerX - x, bubble.centerY - y)
                    assertTrue(distance >= diameter / 2 + fingerRadius)
                }
            }
        }
    }

    @Test
    fun theBubbleSitsAboveTheFingerWhenThereIsRoom() {
        val layout = layout(ThumbSide.Right)
        val y = (layout.geometry.top + layout.geometry.bottom) / 2

        val bubble = place(y, layout, waveReach = 20f)

        assertEquals(y - 48f, bubble.centerY, 0.001f)
    }
}
