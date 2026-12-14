package dev.sebesta.dastlauncher.feature.home.arbiter

internal sealed interface ArbiterEffect {
    data class RailDown(val x: Float, val y: Float) : ArbiterEffect

    data class RailMove(val x: Float, val y: Float) : ArbiterEffect

    data object RailUp : ArbiterEffect

    data object RailCancel : ArbiterEffect

    /** [pull] is how far the row has been pulled toward the edge [towardThumb] names, never negative. */
    data class SwipeMoved(val key: String, val pull: Float, val towardThumb: Boolean = true) : ArbiterEffect

    data class SwipeArmed(val key: String) : ArbiterEffect

    data class SwipeDisarmed(val key: String) : ArbiterEffect

    /** An armed row swipe lifted; [towardThumb] picks which of the two row-swipe bindings runs. */
    data class SwipeCommitted(val key: String, val towardThumb: Boolean = true) : ArbiterEffect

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

    /** The long-press time passed on a favourite row: the row is armed for a possible drag. */
    data class DragArmed(val key: String) : ArbiterEffect

    /** A dragging favourite row follows the finger; [offsetY] is its displacement from where it came down. */
    data class DragMoved(val key: String, val offsetY: Float) : ArbiterEffect

    /** A dragging favourite row lifted; [offsetY] is where it ended from where it came down. */
    data class DragCommitted(val key: String, val offsetY: Float) : ArbiterEffect

    /** A favourite drag was taken away; nothing was written and the original order stands. */
    data class DragCancelled(val key: String) : ArbiterEffect

    /** A long-press on the widget in the column. */
    data object WidgetLongPressed : ArbiterEffect

    /** A long-press on empty space, which asks for the widget picker until the home menu exists. */
    data object EmptySpaceLongPressed : ArbiterEffect

    /** A quick tap on empty space while at rest, fed to empty-space double-tap detection when enabled. */
    data class EmptySpaceTapped(val x: Float, val y: Float) : ArbiterEffect
}
