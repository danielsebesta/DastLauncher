package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class ActiveConnectedButtonCornersTest {
    @Test
    fun `a tall first tile keeps its outer corners and softens its inner corners`() {
        val active = activeConnectedButtonCorners(connectedButtonCorners(SegmentedPosition.First), compact = false)

        assertEquals(TileCorners(topStart = 20.dp, topEnd = 14.dp, bottomEnd = 14.dp, bottomStart = 20.dp), active)
    }

    @Test
    fun `a tall middle tile is evenly rounded without becoming a pill`() {
        val active = activeConnectedButtonCorners(connectedButtonCorners(SegmentedPosition.Middle), compact = false)

        assertEquals(TileCorners.all(14.dp), active)
    }

    @Test
    fun `a tall last tile mirrors the first`() {
        val active = activeConnectedButtonCorners(connectedButtonCorners(SegmentedPosition.Last), compact = false)

        assertEquals(TileCorners(topStart = 14.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 14.dp), active)
    }

    @Test
    fun `a compact tile still becomes a full pill`() {
        val active = activeConnectedButtonCorners(connectedButtonCorners(SegmentedPosition.First), compact = true)

        assertEquals(TileCorners.all(32.dp), active)
    }
}
