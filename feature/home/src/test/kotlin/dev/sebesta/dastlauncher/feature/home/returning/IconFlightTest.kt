package dev.sebesta.dastlauncher.feature.home.returning

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IconFlightTest {
    private val screen = Size(1080f, 2400f)

    @Test
    fun `the icon ends exactly in its place, also when the spring overshoots`() {
        val icon = iconAt(Offset(125f, 630f))
        val flight = IconFlight(icon, screen)

        listOf(1f, 1.03f).forEach { assertEquals(Rect(Offset.Zero, icon.size), flight.boundsAt(it)) }
    }

    @Test
    fun `it starts as large as the window and only gets smaller`() {
        val flight = IconFlight(iconAt(Offset(125f, 630f)), screen)
        val widths = (0..10).map { flight.boundsAt(it / 10f).width }

        assertEquals(screen.width * 0.3f, widths.first(), 0.01f)
        widths.zipWithNext { before, after -> assertTrue(after < before) }
    }

    @Test
    fun `it keeps to the window wherever the icon has its place`() {
        val upperLeft = startOffset(Offset(125f, 630f))
        val lowerLeft = startOffset(Offset(125f, 1472f))
        val upperRight = startOffset(Offset(955f, 630f))

        assertTrue(upperLeft.x > 0f && upperLeft.y > 0f)
        assertTrue(lowerLeft.x > 0f && lowerLeft.y < 0f)
        assertEquals(-upperLeft.x, upperRight.x, 0.01f)
    }

    private fun startOffset(center: Offset): Offset {
        val icon = iconAt(center)
        return IconFlight(icon, screen).boundsAt(0f).center - Offset(icon.width / 2f, icon.height / 2f)
    }

    private fun iconAt(center: Offset) = Rect(center - Offset(52f, 52f), Size(104f, 104f))
}
