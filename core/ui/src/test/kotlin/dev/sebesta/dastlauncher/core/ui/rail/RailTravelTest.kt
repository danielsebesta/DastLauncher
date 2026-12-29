package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.animation.core.spring
import androidx.compose.runtime.BroadcastFrameClock
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RailTravelTest {
    private val clock = BroadcastFrameClock()
    private var now = 0L

    @Test
    fun `the rail springs back to its place after a lift and after a cancel`() {
        listOf(RailInput.Up, RailInput.Cancel).forEach { end ->
            ABOVE_AND_BELOW.forEach { y ->
                val rail = controller()
                val rest = heights(rail)
                rail.touchTheMiddle()
                rail.onMove(ON_RAIL, y)
                val pulled = heights(rail)
                assertTrue("$end at $y", pulled != rest)

                rail.onEnd(end)
                assertEquals("$end at $y", pulled, heights(rail))
                frames(3)
                val onTheWay = heights(rail).first()
                assertTrue("$end at $y", onTheWay != rest.first() && onTheWay != pulled.first())
                frames(SETTLED)
                assertEquals("$end at $y", rest, heights(rail))
            }
        }
    }

    @Test
    fun `a touch during the way back starts from the resting rail and stays there`() {
        val rail = controller()
        val rest = heights(rail)
        rail.touchTheMiddle()
        rail.onMove(ON_RAIL, ABOVE_AND_BELOW.first())
        rail.onEnd(RailInput.Up)
        frames(3)

        rail.touchTheMiddle()

        assertEquals(rest, heights(rail))
        assertEquals(MIDDLE, rail.selectedEntry.intValue)
        frames(SETTLED)
        assertEquals(rest, heights(rail))
    }

    @Test
    fun `the resting layout never moves with the finger`() {
        val rail = controller()
        val layout = rail.layout
        rail.touchTheMiddle()

        ABOVE_AND_BELOW.forEach { y ->
            rail.onMove(ON_RAIL, y)
            assertEquals(layout, rail.layout)
        }
    }

    @Test
    fun `the rail waits while an app is chosen and then glides to the finger`() {
        val rail = controller(chooses = true)
        val rest = heights(rail)
        rail.touchTheMiddle()
        rail.onMove(DEEP, rail.layout.geometry.centerY(MIDDLE))
        rail.onMove(DEEP, HIGH)
        assertTrue(rail.choosing.value)
        assertEquals(rest, heights(rail))

        rail.onMove(ON_RAIL, HIGH)
        rail.onMove(ON_RAIL, HIGH)
        assertEquals(rest.first(), heights(rail).first(), 0.01f)

        val way = List(SETTLED) {
            frames(1)
            heights(rail).first()
        }
        val steps = (listOf(rest.first()) + way).zipWithNext { before, after -> before - after }
        val distance = rest.first() - way.last()
        assertTrue("$steps", steps.all { it >= 0f && it < distance / 2 })
        assertEquals(HIGH + rail.layout.geometry.pitch, way.last(), 0.01f)
    }

    @Test
    fun `with reduced motion the rail reaches the finger and its place at once`() {
        val rail = controller(chooses = true).apply { reducedMotion = true }
        val rest = heights(rail)
        rail.touchTheMiddle()
        rail.onMove(DEEP, HIGH)
        rail.onMove(ON_RAIL, HIGH)
        assertEquals(HIGH + rail.layout.geometry.pitch, heights(rail).first(), 0.01f)

        rail.onEnd(RailInput.Up)
        assertEquals(rest, heights(rail))
    }

    @Test
    fun `a rail that does not ask to move stays under a finger past its ends`() {
        listOf(0, 15, 100).forEach { spacing ->
            val rail = controller(layout = layout(RailLook(spacingPercent = spacing)))
            assertStays(rail)
        }
    }

    @Test
    fun `the rail of the widget picker does not move even when the one on Home does`() {
        assertStays(controller(layout = movableLayout().inside(width = 312f, top = 72f)))
        assertStays(controller(layout = movableLayout().inside(width = 312f, top = 72f, entryCount = 7)))
    }

    private fun assertStays(rail: RailController) {
        val rest = heights(rail)
        rail.onDown(rail.layout.strip.left + 1f, rail.layout.geometry.centerY(1))
        ABOVE_AND_BELOW.forEach { y ->
            rail.onMove(rail.layout.strip.left + 1f, y)
            rest.zip(heights(rail)).forEach { (before, after) -> assertEquals(before, after, 0.01f) }
        }
    }

    private fun RailController.touchTheMiddle() = onDown(ON_RAIL, layout.geometry.centerY(MIDDLE))

    private fun frames(count: Int) = repeat(count) {
        now += FRAME_NANOS
        clock.sendFrame(now)
    }

    private fun heights(rail: RailController): List<Float> =
        rail.frame().let { frame -> List(rail.layout.geometry.count, frame::glyphY) }

    private fun layout(look: RailLook = RailLook()) = RailLayout.compute(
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

    private fun movableLayout() = layout().movableWithin(top = 40f, bottom = 780f)

    private fun controller(chooses: Boolean = false, layout: RailLayout = movableLayout()) = RailController(
        scope = CoroutineScope(Dispatchers.Unconfined + clock),
        haptics = {},
        layout = layout,
        config = RailConfig(
            geometry = layout.geometry,
            tickStrengths = List(layout.geometry.count) { TickStrength.Letter },
            ticksEnabled = true,
            chooseEnabled = chooses,
            chooseEngageDistance = 72f,
            chooseDisengageDistance = 48f,
        ),
    ).apply {
        settleSpec = spring(dampingRatio = 0.8f, stiffness = 380f)
        followSpec = spring(dampingRatio = 1f, stiffness = 3800f)
        wave = WaveShape(restInset = 24f, margin = 61f, baseShare = 0.25f, peakShare = 1f)
    }

    private companion object {
        const val COUNT = 20
        const val MIDDLE = 9
        const val ON_RAIL = 390f
        const val DEEP = 200f
        const val HIGH = 120f
        const val SETTLED = 150
        const val FRAME_NANOS = 16_000_000L
        val ABOVE_AND_BELOW = listOf(0f, 800f)
    }
}
