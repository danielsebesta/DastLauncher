package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.BroadcastFrameClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeSearchTransitionTest {
    @Test
    fun dragProgressIsClampedAndCancelledIntoACleanReset() = runTest {
        val transition = HomeSearchTransition(this)

        transition.beginDrag()
        assertTrue(transition.mounted)
        assertTrue(transition.dragging)
        assertFalse(transition.committed)
        assertFalse(transition.keyboardEnabled)

        transition.dragTo(2.5f)
        assertEquals(1f, transition.progress.floatValue, 0f)
        transition.dragTo(-1f)
        assertEquals(0f, transition.progress.floatValue, 0f)

        transition.release(commit = false, reducedMotion = true)
        assertFalse(transition.dragging)
        assertFalse(transition.committed)
        assertFalse(transition.mounted)
        assertFalse(transition.keyboardEnabled)
        assertEquals(0f, transition.progress.floatValue, 0f)
    }

    @Test
    fun commitSettlesToFullWithTheKeyboardEnabled() = runTest {
        val transition = HomeSearchTransition(this)
        val commits = mutableListOf<Boolean>()

        transition.beginDrag()
        transition.dragTo(0.5f)
        commits += transition.consumeDragCommit()
        transition.release(commit = true, reducedMotion = true)
        commits += transition.consumeDragCommit()

        assertEquals(listOf(false, true), commits)
        assertTrue(transition.mounted)
        assertTrue(transition.committed)
        assertTrue(transition.keyboardEnabled)
        assertFalse(transition.dragging)
        assertEquals(1f, transition.progress.floatValue, 0f)
        assertFalse(transition.consumeDragCommit())

        transition.close(reducedMotion = true)
        assertFalse(transition.mounted)
        assertFalse(transition.committed)
        assertFalse(transition.keyboardEnabled)
        assertEquals(0f, transition.progress.floatValue, 0f)
    }

    @Test
    fun closeImmediatelyCancelsEverything() = runTest {
        val transition = HomeSearchTransition(this)
        transition.beginDrag()
        transition.dragTo(0.7f)

        transition.closeImmediately()

        assertFalse(transition.mounted)
        assertFalse(transition.dragging)
        assertFalse(transition.committed)
        assertFalse(transition.keyboardEnabled)
        assertEquals(0f, transition.progress.floatValue, 0f)
    }

    @Test
    fun theKeyboardIsEnabledAsSoonAsTheSwipeCommits() = runTest {
        val frames = Frames(this)
        val transition = draggedTo(0.5f, frames)

        transition.release(commit = true, reducedMotion = false)
        frames.advance(1)

        assertTrue(transition.keyboardEnabled)
        assertTrue(transition.progress.floatValue < 1f)
        transition.closeImmediately()
    }

    @Test
    fun aFlickCarriesItsSpeedIntoTheSettle() = runTest {
        val flicked = framesToOpen(velocity = 8f)
        val released = framesToOpen(velocity = 0f)

        assertTrue("$flicked frames after a flick, $released after a slow release", flicked < released)
    }

    @Test
    fun theSettleNeverTurnsBackOnceSearchIsInPlace() = runTest {
        val frames = Frames(this)
        val transition = draggedTo(0.4f, frames)
        transition.release(commit = true, reducedMotion = false, velocity = 20f)

        val path = List(SETTLE_FRAMES) {
            frames.advance(1)
            transition.shownProgress()
        }

        assertTrue(path.toString(), path.zipWithNext().all { (before, after) -> after >= before })
        assertEquals(1f, transition.progress.floatValue, 0f)
    }

    @Test
    fun closingWhileSearchOpensKeepsTheMotionContinuousAndEndsClosed() = runTest {
        val frames = Frames(this)
        val transition = HomeSearchTransition(frames.scope)
        transition.open(reducedMotion = false)
        frames.advance(4)
        val before = transition.progress.floatValue

        transition.close(reducedMotion = false)
        frames.advance(2)
        assertTrue(transition.progress.floatValue > before)
        assertTrue(transition.mounted)

        frames.advance(SETTLE_FRAMES)
        assertFalse(transition.mounted)
        assertEquals(0f, transition.progress.floatValue, 0f)
    }

    private fun TestScope.framesToOpen(velocity: Float): Int {
        val frames = Frames(this)
        val transition = draggedTo(0.4f, frames)
        transition.release(commit = true, reducedMotion = false, velocity = velocity)
        return generateSequence(0) { it + 1 }.first {
            frames.advance(1)
            transition.shownProgress() == 1f
        }
    }

    private fun draggedTo(progress: Float, frames: Frames) = HomeSearchTransition(frames.scope).apply {
        beginDrag()
        dragTo(progress)
    }

    private class Frames(test: TestScope) {
        private val clock = BroadcastFrameClock()
        private var count = 0L
        val scope = CoroutineScope(UnconfinedTestDispatcher(test.testScheduler) + clock)

        fun advance(frames: Int) = repeat(frames) { clock.sendFrame(++count * FRAME_NANOS) }
    }

    private companion object {
        const val FRAME_NANOS = 16_000_000L
        const val SETTLE_FRAMES = 40
    }
}
