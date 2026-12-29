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
    fun `no letter changes its height on touch or while the finger stays along the rail`() {
        LOOKS.forEach { look ->
            val rail = controller(look)
            val atRest = heights(rail)

            rail.onDown(x = 390f, y = 500f)
            assertEquals(atRest, heights(rail))

            listOf(520f, 640f, 680f, 450f, 380f).forEach { y ->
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
    fun `a finger past an end takes the rail with it, up to the safe area, and lifting puts it back`() {
        val rail = controller(RailLook())
        val rest = heights(rail)
        val pitch = rail.layout.geometry.pitch
        rail.onDown(x = 390f, y = rail.layout.geometry.centerY(FINGER))

        rail.onMove(x = 390f, y = 0f)
        assertEquals(rail.layout.travelTop + pitch / 2, rail.layout.geometry.centerY(0), 0.01f)
        assertEquals(0, rail.selectedEntry.intValue)

        rail.onMove(x = 390f, y = 800f)
        assertEquals(rail.layout.travelBottom - pitch / 2, rail.layout.geometry.centerY(COUNT - 1), 0.01f)
        assertEquals(COUNT - 1, rail.selectedEntry.intValue)

        rail.onEnd(RailInput.Up)
        assertEquals(rest, heights(rail))
    }

    @Test
    fun `a touch at the other edge scrubs a rail that stays on its side`() {
        val rail = controller(RailLook()).apply { otherSideReach = 100f }
        val strip = rail.layout.strip

        rail.onDown(x = 10f, y = rail.layout.geometry.centerY(FINGER))

        assertEquals(strip, rail.layout.strip)
        assertEquals(FINGER, rail.selectedEntry.intValue)
        assertTrue(rail.frame().glyphOffset(FINGER) > 0f)
    }

    @Test
    fun `holding the finger on the rail keeps every letter where the wave put it`() {
        listOf(390f, 10f).forEach { x ->
            val rail = controller(RailLook()).apply { otherSideReach = 100f }
            val y = rail.layout.geometry.centerY(FINGER)
            rail.onDown(x = x, y = y)
            val held = places(rail)

            repeat(HELD_EVENTS) { rail.onMove(x = x, y = y) }
            assertEquals(held, places(rail))

            listOf(-TREMOR to TREMOR, TREMOR to -TREMOR, 0f to 0f).forEach { (sideways, down) ->
                rail.onMove(x = x + sideways, y = y + down)
                held.zip(places(rail)).forEach { (before, after) ->
                    assertEquals("finger at $x", before.first, after.first, TREMOR)
                    assertEquals("finger at $x", before.second, after.second, 0f)
                }
            }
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
            bubble.path = BubblePath(letterGap = 11f, edgePadding = 10f)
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

    private fun places(rail: RailController): List<Pair<Float, Float>> =
        rail.frame().let { frame -> List(COUNT) { frame.glyphOffset(it) to frame.glyphY(it) } }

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
            travelTop = 40f,
            travelBottom = 780f,
        )
        return RailController(
            scope = CoroutineScope(Dispatchers.Unconfined),
            haptics = {},
            layout = layout,
            config = RailConfig(layout.geometry, List(COUNT) { TickStrength.Letter }, true, false, 0f, 0f),
        ).apply {
            reducedMotion = true
            wave = WaveShape(restInset = 24f, margin = 61f, baseShare = 0.25f, peakShare = 0.28f)
        }
    }

    private companion object {
        const val COUNT = 20
        const val FINGER = 9
        const val HELD_EVENTS = 50
        const val TREMOR = 3f
        val LOOKS = listOf(0, 40, 100).map { RailLook(spacingPercent = it) }
    }
}
