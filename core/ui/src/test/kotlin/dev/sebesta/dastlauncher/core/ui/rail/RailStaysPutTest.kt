package dev.sebesta.dastlauncher.core.ui.rail

import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RailStaysPutTest {
    @Test
    fun `no letter changes its height on touch, while scrubbing or after it`() {
        LOOKS.forEach { look ->
            val rail = controller(look)
            val atRest = heights(rail)

            rail.onDown(x = 390f, y = 500f)
            assertEquals(atRest, heights(rail))

            listOf(520f, 640f, 700f, 790f, 300f, 0f).forEach { y ->
                rail.onMove(x = 390f, y = y)
                assertEquals("look $look, finger at $y", atRest, heights(rail))
            }
            rail.onMove(x = 150f, y = 450f)
            assertEquals(atRest, heights(rail))

            rail.onEnd(RailInput.Up)
            assertEquals(atRest, heights(rail))
        }
    }

    @Test
    fun `the letters by the finger move sideways`() {
        val rail = controller(RailLook())
        assertEquals(0f, rail.frame().glyphOffset(FINGER), 0f)

        rail.onDown(x = 390f, y = rail.layout.geometry.centerY(FINGER))

        val frame = rail.frame()
        assertTrue(frame.glyphOffset(FINGER) > 40f)
        assertTrue(frame.glyphOffset(FINGER) > frame.glyphOffset(FINGER + 1))
        assertTrue(frame.glyphOffset(FINGER + 1) > frame.glyphOffset(FINGER + 2))
    }

    @Test
    fun `a finger past an end keeps the last letter`() {
        val rail = controller(RailLook())
        rail.onDown(x = 390f, y = 500f)

        rail.onMove(x = 390f, y = 790f)

        assertEquals(COUNT - 1, rail.selectedEntry.intValue)
    }

    @Test
    fun `the bubble opens beside its letter and never over it`() {
        val rail = controller(RailLook()).apply {
            bubble.path = BubblePath(letterGap = 11f, fingerGap = 44f, edgePadding = 10f, tremble = 4f)
            fallbackBubbleDiameter = 40f
        }
        rail.place(edgeDistance = 24f, y = rail.layout.geometry.centerY(FINGER))

        val letterAtRest = rail.layout.safeRight - 24f
        val radius = 40f * RailTokens.BUBBLE_HIDDEN_SCALE / 2f

        assertEquals(letterAtRest - 11f, rail.bubbleX() + radius, 0.01f)
    }

    @Test
    fun `the letter gains its weight as the wave settles, not while the finger is down`() {
        val rail = controller(RailLook())
        assertEquals(1f, rail.emphasis, 0f)

        rail.onDown(x = 390f, y = 500f)
        assertEquals(0f, rail.emphasis, 0f)

        rail.onEnd(RailInput.Up)
        assertEquals(1f, rail.emphasis, 0f)
    }

    private fun heights(rail: RailController): List<Float> = rail.frame().let { frame -> List(COUNT, frame::glyphY) }

    private fun controller(look: RailLook): RailController {
        val layout = RailLayout.compute(
            windowWidth = 400f,
            top = 100f,
            bottom = 700f,
            entryCount = COUNT,
            stripWidth = 48f,
            closestPitch = 17f,
            widestPitch = 48f,
            thumbSide = ThumbSide.Right,
            look = look,
        )
        return RailController(
            scope = CoroutineScope(Dispatchers.Unconfined),
            haptics = {},
            layout = layout,
            config = RailConfig(layout.geometry, List(COUNT) { TickStrength.Letter }, true, false, 0f, 0f),
        ).apply {
            reducedMotion = true
            wave = WaveShape(restInset = 24f, lead = 72f, margin = 61f, give = 56f, tipRadius = 60f, reachShare = 0.6f)
        }
    }

    private companion object {
        const val COUNT = 20
        const val FINGER = 9
        val LOOKS = listOf(0, 40, 100).map { RailLook(spacingPercent = it) }
    }
}
