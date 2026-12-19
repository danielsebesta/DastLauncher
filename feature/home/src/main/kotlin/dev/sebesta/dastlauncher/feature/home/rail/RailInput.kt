package dev.sebesta.dastlauncher.feature.home.rail

internal sealed interface RailInput {
    data class Down(val y: Float, val inward: Float) : RailInput

    data class Move(val y: Float, val inward: Float) : RailInput

    data object Up : RailInput

    data object Cancel : RailInput
}
