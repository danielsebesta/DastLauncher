package dev.sebesta.dastlauncher.feature.home.arbiter

internal sealed interface ArbiterEffect {
    data class RailDown(val x: Float, val y: Float) : ArbiterEffect

    data class RailMove(val x: Float, val y: Float) : ArbiterEffect

    data object RailUp : ArbiterEffect

    data object RailCancel : ArbiterEffect

    /** [inward] is how far the row has been pulled toward the middle of the screen, never negative. */
    data class SwipeMoved(val key: String, val inward: Float) : ArbiterEffect

    data class SwipeArmed(val key: String) : ArbiterEffect

    data class SwipeDisarmed(val key: String) : ArbiterEffect

    data class SwipeCommitted(val key: String) : ArbiterEffect

    data class SwipeCancelled(val key: String) : ArbiterEffect

    data class LongPressed(val key: String) : ArbiterEffect
}
