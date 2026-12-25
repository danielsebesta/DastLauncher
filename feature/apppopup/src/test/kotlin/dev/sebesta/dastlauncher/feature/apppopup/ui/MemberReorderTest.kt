package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.animation.core.snap
import androidx.compose.runtime.MonotonicFrameClock
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.FolderMember
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MemberReorderTest {
    private val reorder = MemberReorder()
    private val stored = listOf("a", "b", "c", "d")
    private val members = stored.map { FolderMember(it, it, FolderMember.Kind.App, ProfileKind.Personal) }

    private fun shown() = reorder.orderOf(members).map { it.id }

    private fun lift(id: String) {
        stored.forEach { reorder.measured(it, HEIGHT) }
        reorder.begin(id, stored)
    }

    @Test
    fun `a row stays under the finger while the others make room`() {
        lift("a")

        assertEquals(0, reorder.drag(50f))
        assertEquals(50f, reorder.offsetOf("a"))
        assertEquals(1, reorder.drag(20f))

        assertEquals(listOf("b", "a", "c", "d"), shown())
        assertEquals(70f - HEIGHT, reorder.offsetOf("a"))
        assertEquals(0f, reorder.offsetOf("b"))
    }

    @Test
    fun `a trembling finger at the border does not swap the rows back and forth`() {
        lift("a")
        reorder.drag(61f)

        assertEquals(0, reorder.drag(-10f))
        assertEquals(listOf("b", "a", "c", "d"), shown())
    }

    @Test
    fun `one fast move crosses several rows and takes the place of the last one`() {
        lift("a")

        assertEquals(2, reorder.drag(200f))
        assertEquals("c", reorder.drop())
        assertEquals(listOf("b", "c", "a", "d"), shown())
    }

    @Test
    fun `a row cannot leave the list`() {
        lift("d")

        assertEquals(0, reorder.drag(300f))
        assertEquals(0f, reorder.offsetOf("d"))
        assertNull(reorder.drop())
        assertEquals(stored, shown())
    }

    @Test
    fun `the new order holds until the folder has it`() = runTest {
        lift("b")
        reorder.drag(-70f)
        assertEquals("a", reorder.drop())
        withContext(StillClock) { reorder.settle(snap()) }

        reorder.sync(stored)
        assertEquals(listOf("b", "a", "c", "d"), shown())
        reorder.sync(listOf("b", "a", "c", "d"))
        assertEquals(stored, shown())
    }

    @Test
    fun `an app removed meanwhile ends the preview`() = runTest {
        lift("b")
        reorder.drag(-70f)
        reorder.drop()
        withContext(StillClock) { reorder.settle(snap()) }

        reorder.sync(listOf("a", "b", "c"))

        assertEquals(stored, shown())
    }

    private object StillClock : MonotonicFrameClock {
        override suspend fun <R> withFrameNanos(onFrame: (Long) -> R): R = onFrame(0L)
    }

    private companion object {
        const val HEIGHT = 100
    }
}
