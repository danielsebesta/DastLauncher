package dev.sebesta.dastlauncher.core.ui.rail

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RailDotsTest {
    private fun rail(letters: Int) = buildList {
        add(RailEntryKind.Favourites)
        repeat(letters) { add(RailEntryKind.Section) }
        add(RailEntryKind.Settings)
    }

    private fun RailDots.dots(count: Int) = (0 until count).filter(::isDot)

    private fun dotsAt(pitch: Float, kinds: List<RailEntryKind>) =
        RailDots.of(kinds, pitch, tightestPitch = 14f, letterPitch = 22f)

    @Test
    fun withEnoughRoomEveryLetterIsDrawn() {
        val kinds = rail(letters = 26)

        listOf(14f, 17f, 22f).forEach { pitch ->
            val dots = dotsAt(pitch, kinds)

            assertTrue(dots.dots(kinds.size).isEmpty())
            assertEquals(pitch, dots.letterPitch, 0f)
        }
    }

    @Test
    fun aTightRailKeepsBothEndsTheStarAndTheGear() {
        val kinds = rail(letters = 26)

        listOf(13f, 9f, 6f).forEach { pitch ->
            val dots = dotsAt(pitch, kinds)

            assertTrue(dots.dots(kinds.size).isNotEmpty())
            listOf(0, 1, kinds.lastIndex - 1, kinds.lastIndex).forEach { assertFalse(dots.isDot(it)) }
        }
    }

    @Test
    fun theLettersThatStayHaveTheComfortableDistance() {
        val kinds = rail(letters = 27)

        listOf(13f, 9f, 8f).forEach { pitch ->
            val dots = dotsAt(pitch, kinds)
            val shown = (1 until kinds.lastIndex).filterNot(dots::isDot)

            shown.zipWithNext { first, second -> assertTrue((second - first) * pitch >= 22f) }
            assertTrue(dots.letterPitch > pitch)
        }
    }

    @Test
    fun twoLettersAreNeverDots() {
        assertTrue(dotsAt(5f, rail(letters = 2)).dots(4).isEmpty())
    }

    @Test
    fun aTouchOnADotStillSelectsItsOwnLetter() {
        val kinds = rail(letters = 26)
        val geometry = RailGeometry(top = 0f, pitch = 10f, count = kinds.size)
        val dots = dotsAt(geometry.pitch, kinds)
        val dot = dots.dots(kinds.size).first()

        assertEquals(dot, geometry.position(geometry.centerY(dot)).toInt())
    }
}
