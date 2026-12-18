package dev.sebesta.dastlauncher.core.testing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceMatrixTest {
    @Test
    fun `every configuration has a positive usable window`() {
        DeviceMatrix.entries.forEach { device ->
            assertTrue(device.name, device.widthDp > 0)
            assertTrue(device.name, device.heightDp > 0)
            assertTrue(device.name, device.hingeWidthDp < device.widthDp)
        }
    }

    @Test
    fun `large screen starts at the 600 dp threshold`() {
        assertFalse(DeviceMatrix.Phone.isLargeScreen)
        assertFalse(DeviceMatrix.FlipOpen.isLargeScreen)
        assertTrue(DeviceMatrix.FoldInner.isLargeScreen)
        assertTrue(DeviceMatrix.Tablet.isLargeScreen)
        assertTrue(DeviceMatrix.Desktop.isLargeScreen)
    }

    @Test
    fun `fold scenes carry a hinge and postures`() {
        assertTrue(
            DeviceMatrix.foldScenes.all {
                it.hingeWidthDp > 0 || it == DeviceMatrix.FlipCover ||
                    it == DeviceMatrix.FlipOpen
            },
        )
        assertEquals(DevicePosture.Book, DeviceMatrix.FoldInnerBook.posture)
        assertEquals(DevicePosture.Tabletop, DeviceMatrix.FoldInnerTabletop.posture)
        assertTrue(DeviceMatrix.FoldInnerTabletop.isLandscape)
    }

    @Test
    fun `home scenes cover small square flip fold and tablet`() {
        val names = DeviceMatrix.homeScenes.map { it.name }
        assertEquals(
            listOf("SmallPhone", "Phone", "SquarePhone", "FlipCover", "FlipOpen", "FoldInner", "FoldUltra", "Tablet"),
            names,
        )
    }
}
