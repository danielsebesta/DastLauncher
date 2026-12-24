package dev.sebesta.dastlauncher.home

import android.view.MotionEvent
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LaunchTouchGuardTest {
    private var now = 1_000L
    private val guard = LaunchTouchGuard { now }

    private object TestLifecycleOwner : LifecycleOwner {
        override val lifecycle: Lifecycle get() = error("not needed")
    }

    @Test
    fun aSecondTapWhileTheAppOpensIsSwallowedWhole() {
        guard.onLaunched()
        now += 120

        assertTrue(guard.swallows(MotionEvent.ACTION_DOWN))
        now += OPENING_MILLIS
        assertTrue(guard.swallows(MotionEvent.ACTION_UP))
    }

    @Test
    fun theTapThatOpensTheAppEndsNormally() {
        assertFalse(guard.swallows(MotionEvent.ACTION_DOWN))
        guard.onLaunched()

        assertFalse(guard.swallows(MotionEvent.ACTION_UP))
    }

    @Test
    fun touchesWorkAgainAfterTheOpeningOrBackAtHome() {
        guard.onLaunched()
        now += OPENING_MILLIS
        assertFalse(guard.swallows(MotionEvent.ACTION_DOWN))

        guard.onLaunched()
        guard.onResume(TestLifecycleOwner)
        assertFalse(guard.swallows(MotionEvent.ACTION_DOWN))
    }
}
