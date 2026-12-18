package dev.sebesta.dastlauncher.core.designsystem.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The density preset: Normal is today's pitch, Compact never breaks the touch target, keys round-trip. */
class ListDensityTest {
    @Test
    fun normalIsThePitchTheLauncherAlreadyDraws() {
        assertEquals(Sizes.HomeRowMinHeight, ListDensity.Normal.rowMinHeight)
        assertEquals(Sizes.HomeRowIcon, ListDensity.Normal.iconSize)
        assertEquals(Sizes.AppRowMinHeight, ListDensity.Normal.rowMinHeight)
    }

    @Test
    fun compactStopsAtTheMinimumTouchTarget() {
        assertEquals(Sizes.MinTouchTarget, ListDensity.Compact.rowMinHeight)
        ListDensity.entries.forEach { density ->
            assertTrue(density.rowMinHeight >= Sizes.MinTouchTarget)
            assertTrue(density.iconSize <= density.rowMinHeight)
        }
    }

    @Test
    fun presetsGrowInOrder() {
        assertTrue(ListDensity.Compact.rowMinHeight < ListDensity.Normal.rowMinHeight)
        assertTrue(ListDensity.Normal.rowMinHeight < ListDensity.Large.rowMinHeight)
        assertTrue(ListDensity.Compact.iconSize < ListDensity.Normal.iconSize)
        assertTrue(ListDensity.Normal.iconSize < ListDensity.Large.iconSize)
    }

    @Test
    fun keysRoundTripAndUnknownKeysFallBackToNormal() {
        ListDensity.entries.forEach { density ->
            assertEquals(density, ListDensity.fromKey(density.key))
        }
        assertEquals(ListDensity.Normal, ListDensity.fromKey(null))
        assertEquals(ListDensity.Normal, ListDensity.fromKey("huge"))
    }
}
