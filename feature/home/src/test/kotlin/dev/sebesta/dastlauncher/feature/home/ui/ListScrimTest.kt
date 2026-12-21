package dev.sebesta.dastlauncher.feature.home.ui

import org.junit.Assert.assertEquals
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
}
