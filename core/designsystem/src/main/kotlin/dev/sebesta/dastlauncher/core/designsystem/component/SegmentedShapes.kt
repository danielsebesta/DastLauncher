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

    /**
     * The selected or pressed morph of these corners: outer corners round to a stadium, inner seams only soften,
     * so the group keeps one continuous silhouette in every state and in RTL, where start and end mirror.
     */
    fun active(): TileCorners = TileCorners(
        topStart = activeRadius(topStart),
        topEnd = activeRadius(topEnd),
        bottomEnd = activeRadius(bottomEnd),
        bottomStart = activeRadius(bottomStart),
    )

    private fun activeRadius(radius: Dp): Dp =
        if (radius >= CornerRadius.SegmentedOuter) {
            CornerRadius.ConnectedButtonActive
        } else {
            CornerRadius.ConnectedButtonActiveInner
        }

    companion object {
        fun all(radius: Dp) = TileCorners(radius, radius, radius, radius)
    }
}

/** Resting corners of a connected button tile at [position]: outer at the group's ends, inner at the seams. */
internal fun connectedButtonCorners(position: SegmentedPosition): TileCorners = when (position) {
    SegmentedPosition.Single -> TileCorners.all(CornerRadius.SegmentedOuter)

    SegmentedPosition.First -> TileCorners(
        topStart = CornerRadius.SegmentedOuter,
        topEnd = CornerRadius.SegmentedInner,
        bottomEnd = CornerRadius.SegmentedInner,
        bottomStart = CornerRadius.SegmentedOuter,
    )

    SegmentedPosition.Middle -> TileCorners.all(CornerRadius.SegmentedInner)

    SegmentedPosition.Last -> TileCorners(
        topStart = CornerRadius.SegmentedInner,
        topEnd = CornerRadius.SegmentedOuter,
        bottomEnd = CornerRadius.SegmentedOuter,
        bottomStart = CornerRadius.SegmentedInner,
    )
}

/** Horizontal connected button shape for [position]: the segmented card 20 dp / 4 dp corners; RTL-aware. */
fun connectedButtonShape(position: SegmentedPosition): RoundedCornerShape =
    connectedButtonCorners(position).toShape()

/** Horizontal connected button shape for tile [index] in a group of [count] tiles. */
fun connectedButtonShape(index: Int, count: Int): RoundedCornerShape =
    connectedButtonShape(segmentedPositionFor(index = index, count = count))
