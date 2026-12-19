package dev.sebesta.dastlauncher.core.gestures

import dev.sebesta.dastlauncher.core.model.ThumbSide

fun thumbEdge(thumbSide: ThumbSide = ThumbSide.Default): PhysicalEdge =
    when (thumbSide) {
        ThumbSide.Left -> PhysicalEdge.Left
        ThumbSide.Right -> PhysicalEdge.Right
    }

fun logicalSwipe(
    physicalDirection: PhysicalEdge,
    thumbSide: ThumbSide = ThumbSide.Default,
): LogicalSwipe =
    if (physicalDirection == thumbEdge(thumbSide)) {
        LogicalSwipe.TowardThumb
    } else {
        LogicalSwipe.TowardOtherSide
    }
