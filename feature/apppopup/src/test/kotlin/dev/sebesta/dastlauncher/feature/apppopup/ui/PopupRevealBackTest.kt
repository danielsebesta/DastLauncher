package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.activity.BackEventCompat
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PopupRevealBackTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private lateinit var reveal: PopupReveal
    private var closes = 0

    private fun backEvent(progress: Float) = BackEventCompat(0f, 0f, progress, BackEventCompat.EDGE_LEFT)

    @Test
    fun `a cancelled back gesture grows the popup back to the full card`() {
        compose.setContent {
            reveal = rememberPopupReveal(onClose = { closes++ })
            Box(Modifier)
        }
        compose.waitForIdle()
        assertEquals(1f, reveal.growth, TOLERANCE)

        compose.runOnUiThread {
            val dispatcher = compose.activity.onBackPressedDispatcher
            dispatcher.dispatchOnBackStarted(backEvent(0f))
            dispatcher.dispatchOnBackProgressed(backEvent(1f))
        }
        compose.waitForIdle()
        val shrunk = reveal.growth
        assertTrue("growth while the gesture runs: $shrunk", shrunk < 1f)

        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.dispatchOnBackCancelled() }
        compose.waitForIdle()

        assertEquals(1f, reveal.growth, TOLERANCE)
        assertEquals(0, closes)
    }

    @Test
    fun `a closing folder only gets smaller and lets go of Home soon`() {
        var exits = 0
        compose.setContent {
            reveal = rememberPopupReveal(onClose = { closes++ }, onExit = { exits++ })
            Box(Modifier)
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false

        compose.runOnUiThread { reveal.close() }
        val path = List(FRAMES_TO_CLOSE) {
            compose.mainClock.advanceTimeByFrame()
            reveal.growth
        }

        assertTrue(path.toString(), path.zipWithNext().all { (before, after) -> after <= before })
        assertEquals(0f, path.last(), TOLERANCE)
        assertEquals(1, closes)
        assertEquals(1, exits)
    }

    private companion object {
        const val FRAMES_TO_CLOSE = 13
        const val TOLERANCE = 0.001f
    }
}
