package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.designsystem.motion.HomeMotionDefaults
import dev.sebesta.dastlauncher.feature.home.HomeSearchTransition
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeMotionStateTest {
    @Test
    fun draggingDownFollowsTheResistanceCurveAndReducedMotionSnapsBackOnRelease() = runTest {
        val transition = HomeSearchTransition(this)
        val state = HomeMotionState(this, transition)
        state.density = Density(1f)
        state.reducedMotion = true
        state.searchDragEnabled = true

        state.onVerticalDrag(220f, downward = true)
        val moved = state.overscrollPx.floatValue
        val expected = overscrollOffsetPx(
            220f,
            HomeMotionDefaults.OverscrollMaxTravel.value,
            HomeMotionDefaults.OverscrollResistance.value,
        )
        assertEquals(expected, moved, 0.001f)
        assertTrue(moved >= 72f && moved <= 96f)

        state.onVerticalDragEnd(velocityY = 0f)
        assertEquals(0f, state.overscrollPx.floatValue, 0f)
        assertFalse(transition.mounted)
    }

    @Test
    fun draggingUpDrivesSharedProgressClampsItAndCommitsOnRelease() = runTest {
        val transition = HomeSearchTransition(this)
        val state = HomeMotionState(this, transition)
        var commits = 0
        state.density = Density(1f)
        state.reducedMotion = true
        state.searchDragEnabled = true
        state.onOpenSearchRequested = { commits++ }

        state.onVerticalDrag(95f, downward = false)
        assertTrue(transition.mounted)
        assertTrue(transition.dragging)
        assertEquals(0.5f, transition.progress.floatValue, 0.001f)

        state.onVerticalDrag(500f, downward = false)
        assertEquals(1f, transition.progress.floatValue, 0f)

        state.onVerticalDrag(10f, downward = false)
        assertEquals(10f / HomeMotionDefaults.SearchDragTravel.value, transition.progress.floatValue, 0.001f)

        state.onVerticalDragEnd(velocityY = 0f)
        assertEquals(0, commits)
        assertFalse(transition.dragging)
        assertFalse(transition.mounted)
        assertEquals(0f, transition.progress.floatValue, 0f)
    }

    @Test
    fun aFastFlickCommitsSearchAndResetClearsAnyPartialDrag() = runTest {
        val transition = HomeSearchTransition(this)
        val state = HomeMotionState(this, transition)
        var commits = 0
        state.density = Density(1f)
        state.reducedMotion = true
        state.searchDragEnabled = true
        state.onOpenSearchRequested = { commits++ }

        state.onVerticalDrag(60f, downward = false)
        state.onVerticalDragEnd(velocityY = -1500f)
        assertEquals(1, commits)
        assertTrue(transition.mounted)
        assertTrue(transition.committed)
        assertEquals(1f, transition.progress.floatValue, 0f)
        assertTrue(transition.keyboardEnabled)
        assertTrue(transition.consumeDragCommit())

        transition.closeImmediately()
        state.onVerticalDrag(80f, downward = false)
        assertTrue(transition.dragging)
        state.reset()
        assertFalse(transition.dragging)
        assertFalse(transition.mounted)
        assertEquals(0f, transition.progress.floatValue, 0f)
    }

    @Test
    fun searchDragIsIgnoredWhenUpIsBoundToAnotherAction() = runTest {
        val transition = HomeSearchTransition(this)
        val state = HomeMotionState(this, transition)
        state.density = Density(1f)
        state.reducedMotion = true
        state.searchDragEnabled = false

        state.onVerticalDrag(120f, downward = false)
        state.onVerticalDragEnd(velocityY = -3000f)

        assertFalse(transition.mounted)
        assertFalse(transition.dragging)
        assertEquals(0f, transition.progress.floatValue, 0f)
    }
}
