package dev.sebesta.dastlauncher.core.thumbside

/**
 * Which hand home is mirrored for. Default is [Right] in every locale.
 *
 * One setting mirrors every physical edge: the rail, row swipe toward the thumb, and row swipe toward the other side.
 * The value is a physical edge; it does not flip with layout direction.
 */
enum class ThumbSide {
    Left,
    Right,
    ;

    companion object {
        val Default: ThumbSide = Right
    }
}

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
