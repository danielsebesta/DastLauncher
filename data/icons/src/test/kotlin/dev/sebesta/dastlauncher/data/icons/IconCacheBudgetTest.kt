package dev.sebesta.dastlauncher.data.icons

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IconCacheBudgetTest {
    private val iconBytes = 144L * 144L * 4L

    @Test
    fun `a normal device gets a share of its memory class`() {
        // 6 % of 256 MB is far from both ends for a 144 px icon.
        assertEquals(256L * 1024 * 1024 * 6 / 100, iconMemoryCacheBytes(memoryClassMb = 256, iconSizePx = 144))
    }

    @Test
    fun `a device with little memory still holds a screenful of icons`() {
        assertEquals(64 * iconBytes, iconMemoryCacheBytes(memoryClassMb = 16, iconSizePx = 144))
    }

    @Test
    fun `a device with a lot of memory does not cache more than a long list needs`() {
        assertEquals(600 * iconBytes, iconMemoryCacheBytes(memoryClassMb = 1024, iconSizePx = 144))
    }

    @Test
    fun `the budget grows with the icon size`() {
        assertTrue(iconMemoryCacheBytes(16, 192) > iconMemoryCacheBytes(16, 96))
    }
}
