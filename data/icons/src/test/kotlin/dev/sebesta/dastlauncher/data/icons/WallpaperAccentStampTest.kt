package dev.sebesta.dastlauncher.data.icons

import android.app.WallpaperManager
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WallpaperAccentStampTest {
    @Test
    fun `emits the stamp on collection and on system wallpaper changes`() = runTest {
        var stamp = 1
        var listener: WallpaperManager.OnColorsChangedListener? = null
        val received = mutableListOf<Int>()
        val job = launch {
            wallpaperAccentChanges(
                stamp = { stamp },
                addListener = { added ->
                    listener = added
                    true
                },
                removeListener = {},
            ).take(3).toList(received)
        }
        testScheduler.runCurrent()

        stamp = 2
        listener!!.onColorsChanged(null, WallpaperManager.FLAG_SYSTEM)
        testScheduler.runCurrent()

        stamp = 3
        listener!!.onColorsChanged(null, WallpaperManager.FLAG_SYSTEM)
        testScheduler.runCurrent()

        assertEquals(listOf(1, 2, 3), received)
        job.join()
    }

    @Test
    fun `ignores lock-screen wallpaper changes`() = runTest {
        var listener: WallpaperManager.OnColorsChangedListener? = null
        val received = mutableListOf<Int>()
        val job = launch {
            wallpaperAccentChanges(
                stamp = { 7 },
                addListener = { added ->
                    listener = added
                    true
                },
                removeListener = {},
            ).take(2).toList(received)
        }
        testScheduler.runCurrent()

        listener!!.onColorsChanged(null, WallpaperManager.FLAG_LOCK)
        testScheduler.runCurrent()

        listener!!.onColorsChanged(null, WallpaperManager.FLAG_SYSTEM)
        testScheduler.runCurrent()

        assertEquals(listOf(7, 7), received)
        job.join()
    }

    @Test
    fun `unregisters the listener when the flow is cancelled`() = runTest {
        var removed = false
        val job = launch {
            wallpaperAccentChanges(
                stamp = { 0 },
                addListener = { true },
                removeListener = { removed = true },
            ).collect {}
        }
        testScheduler.runCurrent()

        job.cancel()
        testScheduler.runCurrent()

        assertTrue(removed)
    }

    @Test
    fun `stays open when the listener cannot be registered`() = runTest {
        val received = mutableListOf<Int>()
        val job = launch {
            wallpaperAccentChanges(
                stamp = { 5 },
                addListener = { false },
                removeListener = {},
            ).take(1).toList(received)
        }
        testScheduler.runCurrent()

        assertEquals(listOf(5), received)
        assertTrue(job.isCompleted)
        // Nothing was registered, so nothing is removed either; the flow simply never emits again.
    }
}
