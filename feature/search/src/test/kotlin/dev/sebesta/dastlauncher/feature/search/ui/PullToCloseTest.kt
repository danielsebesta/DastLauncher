package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class PullToCloseTest {
    private var closed = 0
    private val pull = PullToClose(distance = 72f, flingDistance = 24f, flingVelocity = 800f) { closed++ }

    private fun scroll(consumed: Float, left: Float) =
        pull.onPostScroll(Offset(0f, consumed), Offset(0f, left), NestedScrollSource.UserInput)

    @Test
    fun aLongPullOrAFlickCloses() {
        pull.pull(72f)
        pull.release(velocity = 0f)
        assertEquals(1, closed)

        pull.pull(30f)
        pull.release(velocity = 900f)
        assertEquals(2, closed)
    }

    @Test
    fun aShortPullAndOneThatComesBackStayOpen() {
        pull.pull(60f)
        pull.release(velocity = 100f)

        pull.pull(90f)
        pull.pull(-60f)
        pull.release(velocity = 0f)

        assertEquals(0, closed)
    }

    @Test
    fun aListThatStillScrollsIsNotClosed() = runTest {
        scroll(consumed = 0f, left = 60f)
        scroll(consumed = 40f, left = 0f)
        scroll(consumed = 0f, left = 20f)
        pull.onPreFling(Velocity.Zero)

        assertEquals(0, closed)
    }

    @Test
    fun aListAtItsStartCloses() = runTest {
        scroll(consumed = 0f, left = 80f)
        pull.onPreFling(Velocity.Zero)

        assertEquals(1, closed)
    }
}
