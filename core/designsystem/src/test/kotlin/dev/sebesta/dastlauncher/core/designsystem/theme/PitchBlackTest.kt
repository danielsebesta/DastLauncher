package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class PitchBlackTest {
    private val dark = darkColorScheme()

    @Test
    fun `background and the lowest surfaces turn black`() {
        val black = dark.toPitchBlack()

        listOf(
            black.background,
            black.surface,
            black.surfaceDim,
            black.surfaceContainerLowest,
            black.surfaceContainerLow,
        )
            .forEach { assertEquals(Color.Black, it) }
    }

    @Test
    fun `containers above the lowest keep their tone`() {
        val black = dark.toPitchBlack()

        assertEquals(dark.surfaceContainer, black.surfaceContainer)
        assertNotEquals(Color.Black, black.surfaceContainer)
        assertEquals(dark.surfaceContainerHigh, black.surfaceContainerHigh)
        assertNotEquals(Color.Black, black.surfaceContainerHigh)
    }

    @Test
    fun `accent roles are untouched`() {
        assertEquals(dark.primary, dark.toPitchBlack().primary)
    }
}
