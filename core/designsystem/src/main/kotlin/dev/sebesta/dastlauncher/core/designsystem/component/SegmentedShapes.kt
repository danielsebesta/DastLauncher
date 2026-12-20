package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.theme.CornerRadius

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

fun segmentedCardShape(index: Int, count: Int): RoundedCornerShape =
    segmentedCardShape(segmentedPositionFor(index = index, count = count))

internal data class TileCorners(val topStart: Dp, val topEnd: Dp, val bottomEnd: Dp, val bottomStart: Dp) {
    fun toShape(): RoundedCornerShape = RoundedCornerShape(topStart, topEnd, bottomEnd, bottomStart)

    companion object {
        fun all(radius: Dp) = TileCorners(radius, radius, radius, radius)
    }
}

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

internal fun activeConnectedButtonCorners(resting: TileCorners, compact: Boolean): TileCorners {
    if (compact) return TileCorners.all(CornerRadius.ConnectedButtonActive)
    fun soften(corner: Dp): Dp =
        if (corner >=
            CornerRadius.SegmentedOuter
        ) {
            CornerRadius.SegmentedOuter
        } else {
            CornerRadius.ConnectedButtonActiveInner
        }
    return TileCorners(
        topStart = soften(resting.topStart),
        topEnd = soften(resting.topEnd),
        bottomEnd = soften(resting.bottomEnd),
        bottomStart = soften(resting.bottomStart),
    )
}

fun connectedButtonShape(position: SegmentedPosition): RoundedCornerShape =
    connectedButtonCorners(position).toShape()

fun connectedButtonShape(index: Int, count: Int): RoundedCornerShape =
    connectedButtonShape(segmentedPositionFor(index = index, count = count))
