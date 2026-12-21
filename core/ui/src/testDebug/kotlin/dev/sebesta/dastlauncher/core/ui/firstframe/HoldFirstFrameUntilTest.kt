package dev.sebesta.dastlauncher.core.ui.firstframe

import android.view.View
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HoldFirstFrameUntilTest {
    private val view = View(ApplicationProvider.getApplicationContext())
    private val gate = FirstFrameGate()
    private var nowMs = 0L

    private fun drawProceeds(): Boolean = !view.viewTreeObserver.dispatchOnPreDraw()

    private fun hold() = view.holdFirstFrameUntil(gate, limitMs = LIMIT_MS, now = { nowMs })

    @Test
    fun theFirstFrameWaitsWhileTheGateIsClosed() {
        hold()
        nowMs = LIMIT_MS - 1

        assertFalse(drawProceeds())
    }

    @Test
    fun theFirstFrameIsDrawnOnceTheGateOpens() {
        hold()
        assertFalse(drawProceeds())

        gate.open()

        assertTrue(drawProceeds())
    }

    @Test
    fun theFirstFrameIsDrawnAtTheTimeLimitEvenIfSomethingNeverGetsReady() {
        hold()
        nowMs = LIMIT_MS

        assertTrue(drawProceeds())
        assertTrue(gate.isOpen)
    }

    @Test
    fun afterTheFirstFrameNothingIsHeldAgain() {
        hold()
        gate.open()
        assertTrue(drawProceeds())

        nowMs = 0
        assertTrue(drawProceeds())
    }

    private companion object {
        const val LIMIT_MS = 1_000L
    }
}
