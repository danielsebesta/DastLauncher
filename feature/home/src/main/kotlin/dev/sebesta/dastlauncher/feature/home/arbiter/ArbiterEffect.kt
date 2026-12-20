package dev.sebesta.dastlauncher.feature.home.arbiter

internal sealed interface ArbiterEffect {
    data class RailDown(val x: Float, val y: Float) : ArbiterEffect

    data class RailMove(val x: Float, val y: Float) : ArbiterEffect

    data object RailUp : ArbiterEffect

    data object RailCancel : ArbiterEffect

    data class SwipeMoved(val key: String, val pull: Float, val towardThumb: Boolean = true) : ArbiterEffect

    data class SwipeArmed(val key: String) : ArbiterEffect

    data class SwipeDisarmed(val key: String) : ArbiterEffect

    data class SwipeCommitted(val key: String, val towardThumb: Boolean = true) : ArbiterEffect

    data class SwipeCancelled(val key: String) : ArbiterEffect

    data class EmptySpaceSwipePulled(val distance: Float) : ArbiterEffect

    data object EmptySpaceSwipeUpArmed : ArbiterEffect

    data object EmptySpaceSwipeUpCommitted : ArbiterEffect

    data object EmptySpaceSwipeDownArmed : ArbiterEffect

    data object EmptySpaceSwipeDownCommitted : ArbiterEffect

    data class LongPressed(val key: String) : ArbiterEffect

    data class DragArmed(val key: String) : ArbiterEffect

    data class DragMoved(val key: String, val offsetY: Float) : ArbiterEffect

    data class DragCommitted(val key: String, val offsetY: Float) : ArbiterEffect

    data class DragCancelled(val key: String) : ArbiterEffect

    data object WidgetLongPressed : ArbiterEffect

    data object EmptySpaceLongPressed : ArbiterEffect

    data class EmptySpaceTapped(val x: Float, val y: Float) : ArbiterEffect
}
