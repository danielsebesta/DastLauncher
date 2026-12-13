package dev.sebesta.dastlauncher.core.gestures

import dev.sebesta.dastlauncher.core.model.ThumbSide

/** The physical edge where the rail and its touch strip sit for [thumbSide]. */
fun thumbEdge(thumbSide: ThumbSide = ThumbSide.Default): PhysicalEdge =
    when (thumbSide) {
        ThumbSide.Left -> PhysicalEdge.Left
        ThumbSide.Right -> PhysicalEdge.Right
    }

/**
 * Maps a physical swipe direction to the logical row-swipe meaning for [thumbSide].
 *
 * A swipe toward the thumb edge is [LogicalSwipe.TowardThumb]; the opposite is
 * [LogicalSwipe.TowardOtherSide].
 */
fun logicalSwipe(
    physicalDirection: PhysicalEdge,
    thumbSide: ThumbSide = ThumbSide.Default,
): LogicalSwipe =
    if (physicalDirection == thumbEdge(thumbSide)) {
        LogicalSwipe.TowardThumb
    } else {
        LogicalSwipe.TowardOtherSide
    }
