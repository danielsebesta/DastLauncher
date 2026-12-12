package dev.sebesta.dastlauncher.core.designsystem.shape

import android.graphics.Region
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val ROUNDED_SQUARE = "M50,0L92,0C96.42,0 100,4.58 100,8L100,92C100,96.42 96.42,100 92,100L8,100" +
    "C3.58,100 0,96.42 0,92L0,8C0,4.42 3.58,0 8,0L50,0Z"

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SystemIconMaskTest {
    private fun Path.covers(x: Int, y: Int): Boolean {
        val clip = Region(0, 0, 100, 100)
        return Region().apply { setPath(asAndroidPath(), clip) }.contains(x, y)
    }

    @Test
    fun `a device path is used as it is`() {
        val mask = SystemIconMask.path(ROUNDED_SQUARE)

        assertTrue(mask.covers(50, 50))
        assertTrue(mask.covers(50, 2))
        // A rounded square keeps its corners nearly, a circle or squircle would not reach this point.
        assertTrue(mask.covers(6, 6))
        assertFalse(mask.covers(0, 0))
    }

    @Test
    fun `no device path gives the squircle`() {
        val mask = SystemIconMask.path(pathData = null)

        assertTrue(mask.covers(50, 50))
        assertTrue(mask.covers(50, 1))
        assertFalse(mask.covers(6, 6))
        assertFalse(mask.covers(1, 1))
    }

    @Test
    fun `a path that does not parse gives the squircle`() {
        val broken = SystemIconMask.path("not a path")
        val squircle = SystemIconMask.path(pathData = null)

        assertEquals(squircle.covers(6, 6), broken.covers(6, 6))
        assertTrue(broken.covers(50, 50))
    }

    @Test
    fun `an empty path gives the squircle`() {
        assertTrue(SystemIconMask.path("M0,0Z").covers(50, 50))
    }

    @Test
    fun `the squircle fills the whole box`() {
        val bounds = SystemIconMask.path(pathData = null).getBounds()

        assertEquals(0f, bounds.left, 0.5f)
        assertEquals(0f, bounds.top, 0.5f)
        assertEquals(SystemIconMask.PATH_SIZE, bounds.right, 0.5f)
        assertEquals(SystemIconMask.PATH_SIZE, bounds.bottom, 0.5f)
    }

    @Test
    fun `the shape scales the mask to the size it is given`() {
        val shape = SystemIconMask.shape(ROUNDED_SQUARE)

        val outline = shape.createOutline(Size(200f, 400f), LayoutDirection.Ltr, Density(1f)) as Outline.Generic

        val bounds = outline.path.getBounds()
        assertEquals(200f, bounds.right, 1f)
        assertEquals(400f, bounds.bottom, 1f)
    }

    @Test
    fun `this device publishes a mask that parses and fills the middle`() {
        val data = SystemIconMask.deviceMaskPathData()

        val mask = SystemIconMask.path(data)

        assertTrue(mask.covers(50, 50))
        assertFalse(mask.isEmpty)
    }
}
