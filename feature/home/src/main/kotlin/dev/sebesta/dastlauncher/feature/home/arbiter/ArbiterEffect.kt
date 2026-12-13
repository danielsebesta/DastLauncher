package dev.sebesta.dastlauncher.feature.home.arbiter

internal sealed interface ArbiterEffect {
    data class RailDown(val x: Float, val y: Float) : ArbiterEffect

    data class RailMove(val x: Float, val y: Float) : ArbiterEffect

    data object RailUp : ArbiterEffect

    data object RailCancel : ArbiterEffect

    /** [pull] is how far the row has been pulled toward the thumb edge, never negative. */
    data class SwipeMoved(val key: String, val pull: Float) : ArbiterEffect

    data class SwipeArmed(val key: String) : ArbiterEffect

    data class SwipeDisarmed(val key: String) : ArbiterEffect

    data class SwipeCommitted(val key: String) : ArbiterEffect

    data class SwipeCancelled(val key: String) : ArbiterEffect

    /** An upward swipe on empty space has risen far enough to count if the finger lifts now. */
    data object EmptySpaceSwipeUpArmed : ArbiterEffect

    /** The finger lifted after an armed upward swipe on empty space. */
    data object EmptySpaceSwipeUpCommitted : ArbiterEffect

    /** A downward swipe on home at rest has travelled far enough to count if the finger lifts now. */
    data object EmptySpaceSwipeDownArmed : ArbiterEffect

    /** The finger lifted after an armed downward swipe on home. */
    data object EmptySpaceSwipeDownCommitted : ArbiterEffect

    data class LongPressed(val key: String) : ArbiterEffect

    /** A long-press on the widget in the column. */
    data object WidgetLongPressed : ArbiterEffect

    /** A long-press on empty space, which asks for the widget picker until the home menu exists. */
    data object EmptySpaceLongPressed : ArbiterEffect
}
