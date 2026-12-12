package dev.sebesta.dastlauncher.feature.home.data

/** The physical screen edge nearest the user's thumb. It does not follow the layout direction. */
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
}
