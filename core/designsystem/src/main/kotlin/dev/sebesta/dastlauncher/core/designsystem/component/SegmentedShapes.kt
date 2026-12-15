package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.theme.CornerRadius

/** Vertical segmented card shape for [position] (20 dp outer corners, 4 dp inner seams). */
fun segmentedCardShape(position: SegmentedPosition): RoundedCornerShape = when (position) {
    SegmentedPosition.Single -> RoundedCornerShape(CornerRadius.SegmentedOuter)

    SegmentedPosition.First -> RoundedCornerShape(
        topStart = CornerRadius.SegmentedOuter,
        topEnd = CornerRadius.SegmentedOuter,
        bottomEnd = CornerRadius.SegmentedInner,
        bottomStart = CornerRadius.SegmentedInner,
    )

    SegmentedPosition.Middle -> RoundedCornerShape(CornerRadius.SegmentedInner)

    SegmentedPosition.Last -> RoundedCornerShape(
        topStart = CornerRadius.SegmentedInner,
        topEnd = CornerRadius.SegmentedInner,
        bottomEnd = CornerRadius.SegmentedOuter,
        bottomStart = CornerRadius.SegmentedOuter,
    )
}

/** Vertical segmented card shape for item [index] in a group of [count] items. */
fun segmentedCardShape(index: Int, count: Int): RoundedCornerShape =
    segmentedCardShape(segmentedPositionFor(index = index, count = count))

/** Corner radii of one tile, in layout-direction order, so a tile can morph between two sets. */
internal data class TileCorners(val topStart: Dp, val topEnd: Dp, val bottomEnd: Dp, val bottomStart: Dp) {
    fun toShape(): RoundedCornerShape = RoundedCornerShape(topStart, topEnd, bottomEnd, bottomStart)

    companion object {
        fun all(radius: Dp) = TileCorners(radius, radius, radius, radius)
    }
}

/** Resting corners of a connected button tile at [position]: outer at the group's ends, inner at the seams. */
internal fun connectedButtonCorners(position: SegmentedPosition): TileCorners = when (position) {
    SegmentedPosition.Single -> TileCorners.all(CornerRadius.ConnectedButtonOuter)

    SegmentedPosition.First -> TileCorners(
        topStart = CornerRadius.ConnectedButtonOuter,
        topEnd = CornerRadius.ConnectedButtonInner,
        bottomEnd = CornerRadius.ConnectedButtonInner,
        bottomStart = CornerRadius.ConnectedButtonOuter,
    )

    SegmentedPosition.Middle -> TileCorners.all(CornerRadius.ConnectedButtonInner)

    SegmentedPosition.Last -> TileCorners(
        topStart = CornerRadius.ConnectedButtonInner,
        topEnd = CornerRadius.ConnectedButtonOuter,
        bottomEnd = CornerRadius.ConnectedButtonOuter,
        bottomStart = CornerRadius.ConnectedButtonInner,
    )
}

/** Horizontal connected button shape for [position] (24 dp outer corners, 8 dp inner seams; RTL-aware). */
fun connectedButtonShape(position: SegmentedPosition): RoundedCornerShape =
    connectedButtonCorners(position).toShape()

/** Horizontal connected button shape for tile [index] in a group of [count] tiles. */
fun connectedButtonShape(index: Int, count: Int): RoundedCornerShape =
    connectedButtonShape(segmentedPositionFor(index = index, count = count))
