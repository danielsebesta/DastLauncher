package dev.sebesta.dastlauncher.data.apps

import android.app.Activity
import android.os.Bundle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ClipRevealLaunchOriginTest {
    private val row = SourceBounds(0, 600, 1080, 780)
    private val icon = SourceBounds(48, 618, 192, 762)
    private val root = Robolectric.buildActivity(Activity::class.java).setup().visible().get().window.decorView
    private val origin = ClipRevealLaunchOrigin()
    private var asked: Pair<Any?, SourceBounds?>? = null

    private fun attach(found: SourceBounds?) = origin.attach(
        root,
        object : LaunchIconSource {
            override fun boundsOf(target: Any?, near: SourceBounds?): SourceBounds? {
                asked = target to near
                return found
            }

            override fun onLaunched(target: Any?) = Unit
        },
    )

    private fun Bundle.start() = listOf("X", "Y").map { getInt("android:activity.animStart$it") }

    private fun Bundle.extent() = listOf("Width", "Height").map { getInt("android:activity.anim$it") }

    @Test
    fun `an app grows out of its icon and not out of the row`() {
        attach(icon)

        val start = origin.startOf("maps", row)

        assertEquals("maps" to row, asked)
        assertEquals(icon, start.bounds)
        val options = checkNotNull(start.optionsBundle)
        assertEquals(listOf(48, 618), options.start())
        assertEquals(listOf(144, 144), options.extent())
    }

    @Test
    fun `without a visible icon the row is the origin`() {
        listOf(null, SourceBounds(0, 0, 0, 0), SourceBounds(50, 50, 40, 90)).forEach { found ->
            attach(found)

            val start = origin.startOf("maps", row)
            assertEquals(row, start.bounds)
            val options = checkNotNull(start.optionsBundle)
            assertEquals(listOf(0, 600), options.start())
            assertEquals(listOf(1080, 180), options.extent())
        }
    }

    @Test
    fun `without any place the app grows from the middle of the window`() {
        attach(null)

        val start = origin.startOf("maps", SourceBounds(0, 0, 0, 0))

        assertNull(start.bounds)
        assertNull(start.sourceRect)
        val options = checkNotNull(start.optionsBundle)
        assertEquals(listOf(root.width / 2, root.height / 2), options.start())
    }

    @Test
    fun `without a window the system picks its own animation`() {
        assertNull(origin.startOf("maps", null).options)

        attach(icon)
        origin.detach(root)

        assertNull(origin.startOf("maps", row).options)
    }
}
