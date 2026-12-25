package dev.sebesta.dastlauncher.feature.home.arbiter

internal sealed interface ArbiterInput {
    data class Down(val pointer: Long, val x: Float, val y: Float, val target: TouchTarget) : ArbiterInput

    data class Move(val pointer: Long, val x: Float, val y: Float) : ArbiterInput

    data class Up(val pointer: Long, val velocityY: Float = 0f) : ArbiterInput

    data object HoldElapsed : ArbiterInput

    data object LongPressElapsed : ArbiterInput

    data object Cancel : ArbiterInput
}
