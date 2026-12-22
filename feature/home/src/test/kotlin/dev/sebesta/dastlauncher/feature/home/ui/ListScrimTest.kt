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
    fun scrubbingSwapsTheSolidScrimForTheLightVeil() = runTest {
        val scrim = ListScrim()
        scrim.fraction.snapTo(1f)
        assertTrue(scrim.coversWallpaper)

        scrim.scrubVeil.snapTo(1f)

        assertEquals(0f, scrim.solid, 0f)
        assertEquals(1f, scrim.light, 0f)
        assertFalse(scrim.coversWallpaper)
    }

    @Test
    fun theStarOpensTheVeilAsWell() = runTest {
        val scrim = ListScrim()
        scrim.scrubVeil.snapTo(1f)

        assertEquals(0f, scrim.light, 0f)
        assertEquals(0f, scrim.solid, 0f)
    }
}
