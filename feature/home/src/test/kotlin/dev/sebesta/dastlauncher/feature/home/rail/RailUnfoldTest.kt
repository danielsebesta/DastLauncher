package dev.sebesta.dastlauncher.feature.home.rail

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RailUnfoldTest {
    private val rest = RailGeometry(top = 441f, pitch = 20f, count = 16)
    private val room = RailRoom(top = 175f, bottom = 849f, pitch = 27f)

    private fun everyTouch() = (rest.top.toInt()..rest.bottom.toInt()).map { it.toFloat() }

    @Test
    fun theLetterUnderTheFingerStaysUnderIt() {
        everyTouch().forEach { y ->
            assertEquals("touch at $y", rest.position(y), RailUnfold.around(y, rest, room).position(y), 0.001f)
        }
    }

    @Test
    fun theRailNeverShrinksNorLeavesItsRoom() {
        everyTouch().forEach { y ->
            val open = RailUnfold.around(y, rest, room)

            assertTrue("pitch ${open.pitch}", open.pitch in rest.pitch..room.pitch + ROUNDING)
            assertTrue("top ${open.top}", open.top >= room.top - ROUNDING)
            assertTrue("bottom ${open.bottom}", open.bottom <= room.bottom + ROUNDING)
        }
    }

    @Test
    fun aTouchInTheMiddleGetsTheFullPitch() {
        assertEquals(room.pitch, RailUnfold.around(rest.centerY(6), rest, room).pitch, ROUNDING)
    }

    @Test
    fun aTouchOnEitherEndStillOpensTheRail() {
        assertTrue(RailUnfold.around(rest.top, rest, room).pitch > rest.pitch * 1.2f)
        assertEquals(room.pitch, RailUnfold.around(rest.bottom, rest, room).pitch, ROUNDING)
    }

    @Test
    fun aRailWithoutSpareRoomStaysAsItIs() {
        val tight = RailRoom(top = rest.top, bottom = rest.bottom, pitch = 27f)

        assertEquals(rest, RailUnfold.around(rest.centerY(3), rest, tight))
    }

    private companion object {
        const val ROUNDING = 0.001f
    }
}
