package dev.sebesta.dastlauncher.feature.home.rail

internal sealed interface RailInput {
    /** [y] is in window pixels; [inward] is how far the finger is beyond the strip's inner edge. */
    data class Down(val y: Float, val inward: Float) : RailInput

    data class Move(val y: Float, val inward: Float) : RailInput

    data object Up : RailInput

    data object Cancel : RailInput
}
