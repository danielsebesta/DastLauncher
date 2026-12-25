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
    fun aPredictiveBackMakesTheListFollowItsScrim() = runTest {
        val scrim = ListScrim()
        scrim.opening = true
        scrim.fraction.snapTo(1f)
        scrim.backProgress = 0.5f

        assertEquals(0.5f, scrim.visible, 0f)
        assertEquals(scrim.visible, scrim.listAlpha, 0f)
    }

    @Test
    fun aBackThatStartsWhileTheListOpensNeverMakesItJump() = runTest {
        val scrim = ListScrim()
        scrim.opening = true
        scrim.fraction.snapTo(0.5f)
        assertEquals(1f, scrim.listAlpha, 0f)

        scrim.leaveAsPreviewed()
        assertEquals(1f, scrim.listAlpha, 0f)

        scrim.settle()
        scrim.backProgress = 0.2f
        assertEquals(0.8f, scrim.listAlpha, 0f)
        scrim.leaveAsPreviewed()
        assertEquals(0.8f, scrim.listAlpha, 0f)
        assertEquals(0.4f, scrim.visible, 0f)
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

    @Test
    fun theScrimAndTheListFadeWithTheProgressOfBack() = runTest {
        val scrim = ListScrim()
        scrim.opening = true
        scrim.fraction.snapTo(1f)

        assertEquals(
            listOf(1f, 0.75f, 0f, 0f),
            listOf(0f, 0.25f, 1f, 2f).map { progress ->
                scrim.backProgress = progress
                scrim.visible
            },
        )
    }

    @Test
    fun aConfirmedBackGoesOnFromWhatThePreviewShowed() = runTest {
        val scrim = ListScrim()
        scrim.opening = true
        scrim.fraction.snapTo(1f)
        scrim.backProgress = 0.4f
        val previewed = scrim.listAlpha

        scrim.leaveAsPreviewed()

        assertEquals(previewed, scrim.listAlpha, 0f)
        assertEquals(previewed, scrim.visible, 0f)
        scrim.settle()
        assertEquals(1f, scrim.listAlpha, 0f)
    }
}
