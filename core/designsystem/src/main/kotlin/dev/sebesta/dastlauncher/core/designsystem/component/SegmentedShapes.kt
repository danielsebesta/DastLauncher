package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.shape.RoundedCornerShape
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

/** Horizontal connected button shape for [position] (20 dp outer corners, 6 dp inner seams; RTL-aware). */
fun connectedButtonShape(position: SegmentedPosition): RoundedCornerShape = when (position) {
    SegmentedPosition.Single -> RoundedCornerShape(CornerRadius.ConnectedButtonOuter)

    SegmentedPosition.First -> RoundedCornerShape(
        topStart = CornerRadius.ConnectedButtonOuter,
        topEnd = CornerRadius.ConnectedButtonInner,
        bottomEnd = CornerRadius.ConnectedButtonInner,
        bottomStart = CornerRadius.ConnectedButtonOuter,
    )

    SegmentedPosition.Middle -> RoundedCornerShape(CornerRadius.ConnectedButtonInner)

    SegmentedPosition.Last -> RoundedCornerShape(
        topStart = CornerRadius.ConnectedButtonInner,
        topEnd = CornerRadius.ConnectedButtonOuter,
        bottomEnd = CornerRadius.ConnectedButtonOuter,
        bottomStart = CornerRadius.ConnectedButtonInner,
    )
}

/** Horizontal connected button shape for tile [index] in a group of [count] tiles. */
fun connectedButtonShape(index: Int, count: Int): RoundedCornerShape =
    connectedButtonShape(segmentedPositionFor(index = index, count = count))
