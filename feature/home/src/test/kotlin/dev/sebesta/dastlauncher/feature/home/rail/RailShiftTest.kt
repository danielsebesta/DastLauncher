package dev.sebesta.dastlauncher.feature.home.rail

import org.junit.Assert.assertEquals
import org.junit.Test

class RailShiftTest {
    private val geometry = RailGeometry(top = 300f, pitch = 15f, count = 28)

    private fun drag(vararg fingers: Float): Float =
        fingers.fold(0f) { shift, y -> RailShift.following(y, shift, geometry) }

    @Test
    fun theRailStaysPutWhileTheFingerIsOnIt() {
        assertEquals(0f, drag(300f, 500f, 720f, 310f), 0f)
    }

    @Test
    fun aFingerPastAnEndTakesTheWholeRailAlong() {
        assertEquals(-80f, drag(400f, 220f), 0f)
        assertEquals(60f, drag(400f, 780f), 0f)
    }

    @Test
    fun comingBackItStaysUntilTheOtherEndIsReached() {
        assertEquals(-80f, drag(220f, 400f), 0f)
        assertEquals(-80f, drag(220f, 640f), 0f)
        assertEquals(0f, drag(220f, 720f), 0f)
    }
}
