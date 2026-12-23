package dev.sebesta.dastlauncher.feature.home.ui

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ListScrimTest {
    @Test
    fun anOpeningListIsDrawnInFullWhileItsScrimFadesIn() {
        val scrim = ListScrim()
        scrim.opening = true

        assertEquals(0f, scrim.visible, 0f)
        assertEquals(1f, scrim.listAlpha, 0f)
    }

    @Test
    fun aPredictiveBackMakesTheListFollowItsScrim() {
        val scrim = ListScrim()
        scrim.opening = true
        scrim.backProgress = 0.5f

        assertEquals(scrim.visible, scrim.listAlpha, 0f)
    }

    @Test
    fun aClosingListFollowsItsScrim() {
        val scrim = ListScrim()
        scrim.opening = false

        assertEquals(scrim.visible, scrim.listAlpha, 0f)
    }

    @Test
    fun contentTakesTheScrimColoursAsSoonAsTheListOpens() {
        val scrim = ListScrim()
        assertFalse(scrim.carriesText)

        scrim.opening = true

        assertTrue(scrim.carriesText)
        assertFalse("the system bars wait for the scrim", scrim.coversWallpaper)
    }

    @Test
    fun aClosingListKeepsTheScrimColoursWhileTheScrimIsMostlyThere() = runTest {
        val scrim = ListScrim()
        scrim.fraction.snapTo(0.8f)
        assertTrue(scrim.carriesText)

        scrim.fraction.snapTo(0.4f)
        assertFalse(scrim.carriesText)
    }
}
