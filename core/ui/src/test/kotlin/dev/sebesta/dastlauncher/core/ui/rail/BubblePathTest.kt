package dev.sebesta.dastlauncher.core.ui.rail

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BubblePathTest {
    private val path = BubblePath(letterGap = 11f, edgePadding = 10f)

    @Test
    fun theBubbleRestsAheadOfTheLetter() {
        assertEquals(PEAK + 31f, path.centre(PEAK, WIDTH, DIAMETER, dodge = 0f, WIDTH), 0.01f)
    }

    @Test
    fun aDodgedBubbleSitsOnTheThumbSideOfTheLetter() {
        assertEquals(PEAK - 31f, path.centre(PEAK, WIDTH, DIAMETER, dodge = 1f, WIDTH), 0.01f)
    }

    @Test
    fun theBubbleIsNeverCutOff() {
        listOf(0f, 100f, WIDTH).forEach { peak ->
            listOf(-0.2f, 0f, 0.5f, 1f, 1.2f).forEach { dodge ->
                val centre = path.centre(peak, WIDTH, DIAMETER, dodge, WIDTH)
                assertTrue(centre - DIAMETER / 2f >= 10f && centre + DIAMETER / 2f <= WIDTH - 10f)
            }
        }
    }

    private companion object {
        const val WIDTH = 393f
        const val DIAMETER = 40f
        const val PEAK = 134f
    }
}
