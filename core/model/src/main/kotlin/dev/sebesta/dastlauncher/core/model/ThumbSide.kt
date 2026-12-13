package dev.sebesta.dastlauncher.core.model

/**
 * Which hand home is mirrored for. Default is [Right] in every locale.
 *
 * One setting mirrors every physical edge: the rail, row swipe toward the thumb, and row swipe toward the other side.
 * The value is the physical screen edge nearest the thumb; it does not flip with layout direction.
 */
enum class ThumbSide {
    Left,
    Right,
    ;

    /** The sign of a horizontal move toward the middle of the screen. */
    val inwardSign: Float
        get() = if (this == Right) -1f else 1f

    /** The sign of a horizontal move toward the thumb's own edge: the way a row is swiped to open its sheet. */
    val edgeSign: Float
        get() = -inwardSign

    companion object {
        val Default: ThumbSide = Right
    }
}
