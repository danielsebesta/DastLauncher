package dev.sebesta.dastlauncher.feature.home.arbiter

internal sealed interface ArbiterInput {
    data class Down(val pointer: Long, val x: Float, val y: Float, val target: TouchTarget) : ArbiterInput

    data class Move(val pointer: Long, val x: Float, val y: Float) : ArbiterInput

    data class Up(val pointer: Long) : ArbiterInput

    /** The long-press time has passed since the last touch-down. The host measures the time. */
    data object LongPressElapsed : ArbiterInput

    /** The system took the touch, or something made the touch meaningless (a reset, a layout change). */
    data object Cancel : ArbiterInput
}
