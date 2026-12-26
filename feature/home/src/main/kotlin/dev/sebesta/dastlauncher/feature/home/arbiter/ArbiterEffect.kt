package dev.sebesta.dastlauncher.feature.home.arbiter

internal sealed interface ArbiterEffect {
    data class RailDown(val x: Float, val y: Float) : ArbiterEffect

    data class RailMove(val x: Float, val y: Float) : ArbiterEffect

    data object RailUp : ArbiterEffect

    data object RailCancel : ArbiterEffect

    data class SwipeMoved(val key: String, val pull: Float, val towardThumb: Boolean = true) : ArbiterEffect

    data class SwipeArmed(val key: String, val opensPopup: Boolean = false) : ArbiterEffect

    data class SwipeDisarmed(val key: String, val opensPopup: Boolean = false) : ArbiterEffect

    data class SwipeCommitted(
        val key: String,
        val towardThumb: Boolean = true,
        val opensPopup: Boolean = false,
    ) : ArbiterEffect

    data class SwipeCancelled(val key: String, val opensPopup: Boolean = false) : ArbiterEffect

    data class EmptySpaceSwipePulled(
        val distance: Float,
        val downward: Boolean = distance > 0f,
    ) : ArbiterEffect

    data object EmptySpaceSwipeUpCommitted : ArbiterEffect

    data object EmptySpaceSwipeDownCommitted : ArbiterEffect

    data class LongPressed(val key: String) : ArbiterEffect

    data object WidgetLongPressed : ArbiterEffect

    data object EmptySpaceLongPressed : ArbiterEffect

    data class EmptySpaceTapped(val x: Float, val y: Float) : ArbiterEffect
}
