package dev.sebesta.dastlauncher.data.icons

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IconCacheBudgetTest {
    private val iconBytes = 144L * 144L * 4L

    @Test
    fun `a normal device gets a share of its memory class`() {
        assertEquals(24L * 1024 * 1024, iconMemoryCacheBytes(memoryClassMb = 256, iconSizePx = 144))
    }

    @Test
    fun `a device with little memory gets its share, not a fixed floor`() {
        val share = 16L * 1024 * 1024 * 12 / 100
        assertTrue(share < 64 * iconBytes)
        assertEquals(share, iconMemoryCacheBytes(memoryClassMb = 16, iconSizePx = 144))
    }

    @Test
    fun `a bigger icon does not lift the budget past the share`() {
        assertEquals(
            iconMemoryCacheBytes(memoryClassMb = 16, iconSizePx = 96),
            iconMemoryCacheBytes(memoryClassMb = 16, iconSizePx = 192),
        )
    }

    @Test
    fun `a device with a lot of memory does not cache more than a long list needs`() {
        assertEquals(24L * 1024 * 1024, iconMemoryCacheBytes(memoryClassMb = 1024, iconSizePx = 144))
    }

    @Test
    fun `the budget stays under the cap on a generous device`() {
        assertTrue(iconMemoryCacheBytes(1024, 192) <= 24L * 1024 * 1024)
    }
}
