package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class RowBoundsRegistryTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `bounds resolve from the row's live coordinates on read`() {
        val registry = RowBoundsRegistry()
        var coordinates: LayoutCoordinates? = null
        compose.setContent {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .size(120.dp, 48.dp)
                    .onGloballyPositioned { coordinates = it },
            )
        }
        compose.waitForIdle()

        registry.update(RowLayer.AppList, "row", coordinates!!)

        val bounds = registry.boundsOf(RowLayer.AppList, "row")
        assertNotNull(bounds)
        assertTrue(bounds!!.width > 0f && bounds.height > 0f)
        assertEquals(RowRef(RowLayer.AppList, "row"), registry.rowAt(bounds.center.x, bounds.center.y))
        assertEquals(RowRef(RowLayer.AppList, "row"), registry.rowBeside(Offset(bounds.right + 100f, bounds.center.y)))
        assertNull(registry.rowAt(bounds.left - 1f, bounds.center.y))
    }

    @Test
    fun `bounds follow the row when it moves`() {
        val registry = RowBoundsRegistry()
        var coordinates: LayoutCoordinates? = null
        var moved by mutableStateOf(false)
        compose.setContent {
            Box(
                Modifier
                    .fillMaxSize()
                    .offset { IntOffset(if (moved) 100 else 0, 0) }
                    .padding(24.dp)
                    .size(120.dp, 48.dp)
                    .onGloballyPositioned { coordinates = it },
            )
        }
        compose.waitForIdle()
        registry.update(RowLayer.AppList, "row", coordinates!!)
        val before = registry.boundsOf(RowLayer.AppList, "row")!!

        moved = true
        compose.waitForIdle()

        val after = registry.boundsOf(RowLayer.AppList, "row")!!
        assertTrue(after.left > before.left)
        assertEquals(RowRef(RowLayer.AppList, "row"), registry.rowAt(after.center.x, after.center.y))
    }

    @Test
    fun `the nearest row at the finger's height wins`() {
        val registry = RowBoundsRegistry()
        registry.update(RowLayer.AppList, "left") { Rect(0f, 100f, 300f, 156f) }
        registry.update(RowLayer.AppList, "right") { Rect(300f, 100f, 600f, 156f) }
        registry.update(RowLayer.AppList, "below") { Rect(0f, 156f, 300f, 212f) }

        assertEquals("right", registry.rowBeside(Offset(640f, 120f))?.id)
        assertEquals("right", registry.rowBeside(Offset(420f, 120f))?.id)
        assertEquals("left", registry.rowBeside(Offset(120f, 120f))?.id)
        assertEquals("below", registry.rowBeside(Offset(640f, 170f))?.id)
        assertNull(registry.rowBeside(Offset(120f, 40f)))
    }

    @Test
    fun `a removed row answers nothing`() {
        val registry = RowBoundsRegistry()
        var coordinates: LayoutCoordinates? = null
        compose.setContent {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .size(120.dp, 48.dp)
                    .onGloballyPositioned { coordinates = it },
            )
        }
        compose.waitForIdle()
        registry.update(RowLayer.AppList, "row", coordinates!!)

        registry.remove(RowLayer.AppList, "row")

        assertNull(registry.boundsOf(RowLayer.AppList, "row"))
        assertNull(registry.rowAt(60f, 60f))
    }
}
