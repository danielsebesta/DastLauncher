package dev.sebesta.dastlauncher.feature.home.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class RestingBlockOffsetTest {
    @Test
    fun `an untouched home rests lower only in a tall window`() {
        assertEquals(80, shownBlockOffsetDp(storedDp = 80, compactHeight = false))
        assertEquals(0, shownBlockOffsetDp(storedDp = 80, compactHeight = true))
    }

    @Test
    fun `a home the user moved keeps its place in every window`() {
        listOf(-28, 0, 24, 96).forEach { offset ->
            assertEquals(offset, shownBlockOffsetDp(storedDp = offset, compactHeight = false))
            assertEquals(offset, shownBlockOffsetDp(storedDp = offset, compactHeight = true))
        }
    }
}
