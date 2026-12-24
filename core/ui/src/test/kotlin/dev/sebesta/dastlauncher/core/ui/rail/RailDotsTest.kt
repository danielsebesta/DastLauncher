package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.model.RailSize
import dev.sebesta.dastlauncher.core.model.ThumbSide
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

    @Test
    fun withEnoughRoomEveryLetterIsDrawn() {
        RailSize.entries.forEach { size ->
            val kinds = rail(letters = 26)
            val limit = size.comfortablePitch.value

            val dots = RailDots.of(kinds, pitch = limit, comfortablePitch = limit)

            assertTrue(dots.dots(kinds.size).isEmpty())
            assertEquals(limit, dots.letterPitch, 0f)
        }
    }

    @Test
    fun aTightRailKeepsBothEndsTheStarAndTheGear() {
        val kinds = rail(letters = 26)

        listOf(21f, 14f, 9f, 6f).forEach { pitch ->
            val dots = RailDots.of(kinds, pitch, comfortablePitch = 22f)

            assertTrue(dots.dots(kinds.size).isNotEmpty())
            listOf(0, 1, kinds.lastIndex - 1, kinds.lastIndex).forEach { assertFalse(dots.isDot(it)) }
        }
    }

    @Test
    fun theLettersThatStayHaveTheComfortableDistance() {
        val kinds = rail(letters = 27)

        listOf(21f, 14f, 9f).forEach { pitch ->
            val dots = RailDots.of(kinds, pitch, comfortablePitch = 22f)
            val shown = (1 until kinds.lastIndex).filterNot(dots::isDot)

            shown.zipWithNext { first, second -> assertTrue((second - first) * pitch >= 22f) }
            assertTrue(dots.letterPitch > pitch)
        }
    }

    @Test
    fun twoLettersAreNeverDots() {
        assertTrue(RailDots.of(rail(letters = 2), pitch = 5f, comfortablePitch = 22f).dots(4).isEmpty())
    }

    @Test
    fun aTouchOnADotStillSelectsItsOwnLetter() {
        val kinds = rail(letters = 26)
        val geometry = RailGeometry(top = 0f, pitch = 10f, count = kinds.size)
        val dots = RailDots.of(kinds, geometry.pitch, comfortablePitch = 22f)
        val dot = dots.dots(kinds.size).first()

        assertEquals(dot, geometry.position(geometry.centerY(dot)).toInt())
    }

    @Test
    fun largeLettersAreLargerAndCompactOnesSmaller() {
        val density = Density(1f)
        val sizes = RailSize.entries.map { density.railGlyphHeight(size = it) }

        assertEquals(sizes.sorted(), sizes)
        assertEquals(sizes.distinct(), sizes)
    }

    @Test
    fun theLayoutCarriesTheSize() {
        val layout = RailLayout.compute(
            windowWidth = 360f,
            railTop = 0f,
            columnBottom = 600f,
            entryCount = 20,
            stripWidth = 64f,
            minPitch = 14f,
            maxPitch = 48f,
            thumbSide = ThumbSide.Right,
            size = RailSize.Large,
        )

        assertEquals(RailSize.Large, layout.size)
        assertEquals(360f - 64f, layout.strip.left, 0f)
    }
}
