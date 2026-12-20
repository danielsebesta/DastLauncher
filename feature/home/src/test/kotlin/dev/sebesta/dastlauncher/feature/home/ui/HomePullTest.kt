package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.OverscrollEffect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class HomePullTest {
    private class RecordingEffect : OverscrollEffect {
        val deltas = mutableListOf<Float>()
        var flings = 0
        var pulled = 0f

        override val isInProgress: Boolean get() = pulled != 0f

        override fun applyToScroll(
            delta: Offset,
            source: NestedScrollSource,
            performScroll: (Offset) -> Offset,
        ): Offset {
            deltas += delta.y
            pulled += delta.y - performScroll(delta).y
            return delta
        }

        override suspend fun applyToFling(velocity: Velocity, performFling: suspend (Velocity) -> Velocity) {
            flings++
            pulled = 0f
        }
    }

    @Test
    fun aSwipeOnHomeAtRestFeedsTheChangeInDistanceAndScrollsNothing() {
        val effect = RecordingEffect()
        val pull = HomePull().apply { this.effect = effect }

        pull.follow(10f)
        pull.follow(30f)
        pull.follow(-5f)

        assertEquals(listOf(10f, 20f, -35f), effect.deltas)
        assertEquals(-5f, effect.pulled)
    }

    @Test
    fun liftingSettlesAPulledHomeAndStartsTheNextSwipeFromZero() = runTest {
        val effect = RecordingEffect()
        val pull = HomePull().apply {
            this.effect = effect
            scope = this@runTest
        }

        pull.follow(40f)
        pull.release()
        testScheduler.advanceUntilIdle()
        pull.follow(15f)

        assertEquals(1, effect.flings)
        assertEquals(listOf(40f, 15f), effect.deltas)
    }
}
