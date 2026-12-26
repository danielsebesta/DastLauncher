package dev.sebesta.dastlauncher.feature.home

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
    fun commitSettlesToFullAndEnablesKeyboardOnlyWhenDone() = runTest {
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
}
