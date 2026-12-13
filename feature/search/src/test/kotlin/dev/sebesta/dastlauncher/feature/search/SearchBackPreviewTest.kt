package dev.sebesta.dastlauncher.feature.search

import org.junit.Assert.assertEquals
import org.junit.Test

/** Progress → search opacity mapping; progressive back callbacks are not driven under Robolectric. */
class SearchBackPreviewTest {

    @Test
    fun zeroProgressKeepsSearchOpaque() {
        assertEquals(1f, searchBackAlpha(0f, reducedMotion = false))
    }

    @Test
    fun fullProgressRevealsHome() {
        assertEquals(0f, searchBackAlpha(1f, reducedMotion = false))
    }

    @Test
    fun halfProgressHalvesOpacity() {
        assertEquals(0.5f, searchBackAlpha(0.5f, reducedMotion = false), 0f)
    }

    @Test
    fun reducedMotionIgnoresProgressUntilCommit() {
        assertEquals(1f, searchBackAlpha(0f, reducedMotion = true))
        assertEquals(1f, searchBackAlpha(0.7f, reducedMotion = true))
        assertEquals(1f, searchBackAlpha(1f, reducedMotion = true))
    }

    @Test
    fun progressIsClamped() {
        assertEquals(0f, searchBackAlpha(2f, reducedMotion = false))
        assertEquals(1f, searchBackAlpha(-1f, reducedMotion = false))
    }
}
