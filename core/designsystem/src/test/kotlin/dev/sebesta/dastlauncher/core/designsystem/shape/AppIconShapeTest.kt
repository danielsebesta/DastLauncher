package dev.sebesta.dastlauncher.core.designsystem.shape

import android.graphics.Matrix
import android.graphics.Region
import androidx.graphics.shapes.toPath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val BOX = 100
private const val NEAR_CORNER = 3
private const val INSET = 12
private const val UNIT_TOLERANCE = 0.02f

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppIconShapeTest {
    /** The shape's outline scaled to fill the box, as the clip does. */
    private fun coverage(shape: AppIconShape): Region {
        val polygon = checkNotNull(shape.polygon())
        val (left, top, right, bottom) = polygon.calculateBounds()
        val fit = Matrix().apply {
            setScale(BOX / (right - left), BOX / (bottom - top))
            preTranslate(-left, -top)
        }
        val path = polygon.toPath().apply { transform(fit) }
        return Region().apply { setPath(path, Region(0, 0, BOX, BOX)) }
    }

    private fun AppIconShape.covers(x: Int, y: Int) = coverage(this).contains(x, y)

    @Test
    fun `a stored key finds its shape and every shape has its own key`() {
        AppIconShape.entries.forEach { assertEquals(it, AppIconShape.fromKey(it.key)) }
        assertEquals(AppIconShape.entries.size, AppIconShape.entries.map { it.key }.toSet().size)
    }

    @Test
    fun `no stored key or an unknown one means the device mask`() {
        assertEquals(AppIconShape.System, AppIconShape.fromKey(null))
        assertEquals(AppIconShape.System, AppIconShape.fromKey("a_shape_from_a_later_version"))
    }

    @Test
    fun `the classic shapes come before the expressive ones and the system mask is classic`() {
        val firstExpressive = AppIconShape.entries.indexOfFirst { it.isExpressive }

        assertTrue(AppIconShape.entries.drop(firstExpressive).all { it.isExpressive })
        assertFalse(AppIconShape.System.isExpressive)
        assertEquals(
            listOf("Cookie4", "Cookie7", "Clover4", "Arch", "SoftBurst", "Pebble"),
            AppIconShape.entries.filter { it.isExpressive }.map { it.name },
        )
    }

    @Test
    fun `only the system shape takes its outline from the device`() {
        assertNull(AppIconShape.System.polygon())
        AppIconShape.entries.filter { it != AppIconShape.System }.forEach { assertNotNull(it.name, it.polygon()) }
    }

    @Test
    fun `every outline lies in the unit square and spans it, which is what the clip stretches to the icon`() {
        AppIconShape.entries.filter { it != AppIconShape.System }.forEach { shape ->
            val (left, top, right, bottom) = checkNotNull(shape.polygon()).calculateBounds()
            assertTrue(
                "$shape stays inside",
                minOf(left, top) >= -UNIT_TOLERANCE && maxOf(right, bottom) <= 1f + UNIT_TOLERANCE,
            )
            assertEquals("$shape spans", 1f, maxOf(right - left, bottom - top), UNIT_TOLERANCE)
        }
    }

    @Test
    fun `every shape fills the middle of its box and stays inside it`() {
        AppIconShape.entries.filter { it != AppIconShape.System }.forEach { shape ->
            assertTrue("$shape covers the middle", shape.covers(BOX / 2, BOX / 2))
            assertTrue("$shape covers an area worth drawing", coverage(shape).bounds.width() >= BOX - INSET)
        }
    }

    @Test
    fun `a circle leaves the corners empty and a square nearly fills them`() {
        assertFalse(AppIconShape.Circle.covers(NEAR_CORNER, NEAR_CORNER))
        assertFalse(AppIconShape.Squircle.covers(NEAR_CORNER, NEAR_CORNER))
        assertTrue(AppIconShape.Square.covers(NEAR_CORNER, NEAR_CORNER))
    }

    @Test
    fun `a teardrop keeps one corner and rounds the other three`() {
        val corners = listOf(
            NEAR_CORNER to NEAR_CORNER,
            BOX - NEAR_CORNER to NEAR_CORNER,
            NEAR_CORNER to BOX - NEAR_CORNER,
            BOX - NEAR_CORNER to BOX - NEAR_CORNER,
        )

        assertEquals(1, corners.count { (x, y) -> AppIconShape.Teardrop.covers(x, y) })
    }

    @Test
    fun `no two shapes have the same outline`() {
        val shapes = AppIconShape.entries.filter { it != AppIconShape.System }
        val areas = shapes.associateWith { shape ->
            val region = coverage(shape)
            (0 until BOX step 2).sumOf { x -> (0 until BOX step 2).count { y -> region.contains(x, y) } }
        }

        assertEquals(shapes.size, areas.values.toSet().size)
    }
}
