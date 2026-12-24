package dev.sebesta.dastlauncher.core.ui.rail

import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RailControllerFollowTest {
    private val room = RailRoom(top = 100f, bottom = 800f, pitch = 27f)

    @Test
    fun `a rail with room goes along once the finger passes its last letter`() {
        val rail = controller(room)
        rail.onDown(x = 390f, y = 500f)
        val open = rail.frame().glyphY(COUNT - 1) + rail.railDrop()

        rail.onMove(x = 390f, y = 780f)

        assertTrue(rail.railDrop() > 0f)
        assertTrue(rail.frame().glyphY(COUNT - 1) + rail.railDrop() > open)
        assertEquals(COUNT - 1, rail.selectedEntry.intValue)
    }

    @Test
    fun `it stays where it is while the finger is on the letters`() {
        val rail = controller(room)
        rail.onDown(x = 390f, y = 500f)

        rail.onMove(x = 390f, y = 520f)

        assertEquals(0f, rail.railDrop(), 0f)
    }

    @Test
    fun `a rail without room never moves`() {
        val rail = controller(room = null)
        rail.onDown(x = 390f, y = 500f)

        rail.onMove(x = 390f, y = 790f)

        assertEquals(0f, rail.railDrop(), 0f)
        assertEquals(rail.layout.geometry.centerY(0), rail.frame().glyphY(0), 0.01f)
    }

    private fun controller(room: RailRoom?): RailController {
        val layout = RailLayout.compute(
            windowWidth = 400f,
            railTop = 400f,
            columnBottom = 700f,
            entryCount = COUNT,
            stripWidth = 48f,
            minPitch = 14f,
            maxPitch = 20f,
            thumbSide = ThumbSide.Right,
            room = room,
        )
        return RailController(
            scope = CoroutineScope(Dispatchers.Unconfined),
            haptics = {},
            layout = layout,
            config = RailConfig(layout.geometry, List(COUNT) { TickStrength.Letter }, true, false, 0f, 0f),
            initialStrength = 1f,
        ).apply { reducedMotion = true }
    }

    private companion object {
        const val COUNT = 15
    }
}
