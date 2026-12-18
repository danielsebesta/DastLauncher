package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.CornerRadius
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class SegmentedShapesTest {
    private val density = Density(density = 1f)
    private val boxSize = Size(width = 200f, height = 100f)

    @Test
    fun `resolves positions for single, two-item and multi-item groups`() {
        assertEquals(SegmentedPosition.Single, segmentedPositionFor(index = 0, count = 1))

        assertEquals(SegmentedPosition.First, segmentedPositionFor(index = 0, count = 2))
        assertEquals(SegmentedPosition.Last, segmentedPositionFor(index = 1, count = 2))

        assertEquals(SegmentedPosition.First, segmentedPositionFor(index = 0, count = 4))
        assertEquals(SegmentedPosition.Middle, segmentedPositionFor(index = 1, count = 4))
        assertEquals(SegmentedPosition.Middle, segmentedPositionFor(index = 2, count = 4))
        assertEquals(SegmentedPosition.Last, segmentedPositionFor(index = 3, count = 4))
    }

    @Test
    fun `rejects non-positive count and out-of-bounds index`() {
        assertThrows(IllegalArgumentException::class.java) {
            segmentedPositionFor(index = 0, count = 0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            segmentedPositionFor(index = -1, count = 2)
        }
        assertThrows(IllegalArgumentException::class.java) {
            segmentedPositionFor(index = 2, count = 2)
        }
    }

    @Test
    fun `segmented card shapes apply outer 20dp and inner 4dp corners by position`() {
        val outer = CornerRadius.SegmentedOuter.value
        val inner = CornerRadius.SegmentedInner.value
        assertEquals(20.dp, CornerRadius.SegmentedOuter)
        assertEquals(4.dp, CornerRadius.SegmentedInner)

        assertCorners(segmentedCardShape(index = 0, count = 1), outer, outer, outer, outer)
        assertCorners(segmentedCardShape(index = 0, count = 3), outer, outer, inner, inner)
        assertCorners(segmentedCardShape(index = 1, count = 3), inner, inner, inner, inner)
        assertCorners(segmentedCardShape(index = 2, count = 3), inner, inner, outer, outer)
    }

    @Test
    fun `connected button shapes share the segmented card 20dp outer and 4dp inner corners`() {
        val outer = CornerRadius.SegmentedOuter.value
        val inner = CornerRadius.SegmentedInner.value

        assertCorners(connectedButtonShape(index = 0, count = 1), outer, outer, outer, outer)
        assertCorners(connectedButtonShape(index = 0, count = 3), outer, inner, inner, outer)
        assertCorners(connectedButtonShape(index = 1, count = 3), inner, inner, inner, inner)
        assertCorners(connectedButtonShape(index = 2, count = 3), inner, outer, outer, inner)
    }

    @Test
    fun `group gap and connected button height tokens match spec`() {
        assertEquals(2.dp, Spacing.SegmentedGap)
        assertTrue(Sizes.ConnectedButtonMinHeight in 56.dp..64.dp)
    }

    private fun assertCorners(
        shape: RoundedCornerShape,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
    ) {
        assertEquals(topStart, shape.topStart.toPx(boxSize, density), 0.001f)
        assertEquals(topEnd, shape.topEnd.toPx(boxSize, density), 0.001f)
        assertEquals(bottomEnd, shape.bottomEnd.toPx(boxSize, density), 0.001f)
        assertEquals(bottomStart, shape.bottomStart.toPx(boxSize, density), 0.001f)
    }

    @Test
    fun `active favourite tile keeps the group silhouette at the seams`() {
        val first = connectedButtonCorners(SegmentedPosition.First).active()
        assertEquals(CornerRadius.ConnectedButtonActive, first.topStart)
        assertEquals(CornerRadius.ConnectedButtonActive, first.bottomStart)
        assertEquals(CornerRadius.ConnectedButtonActiveInner, first.topEnd)
        assertEquals(CornerRadius.ConnectedButtonActiveInner, first.bottomEnd)

        val middle = connectedButtonCorners(SegmentedPosition.Middle).active()
        assertEquals(TileCorners.all(CornerRadius.ConnectedButtonActiveInner), middle)

        val last = connectedButtonCorners(SegmentedPosition.Last).active()
        assertEquals(CornerRadius.ConnectedButtonActiveInner, last.topStart)
        assertEquals(CornerRadius.ConnectedButtonActive, last.topEnd)
        assertEquals(CornerRadius.ConnectedButtonActive, last.bottomEnd)
        assertEquals(CornerRadius.ConnectedButtonActiveInner, last.bottomStart)

        val single = connectedButtonCorners(SegmentedPosition.Single).active()
        assertEquals(TileCorners.all(CornerRadius.ConnectedButtonActive), single)
    }
}
