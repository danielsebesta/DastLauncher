package dev.sebesta.dastlauncher.feature.home

/** Moving the clock and favourites together, up or down the screen. */
sealed interface HomeBlockEvent : HomeEvent {
    /** "Move clock & favourites" in the glance menu: the edit mode opens. */
    data object MoveRequested : HomeBlockEvent

    /** A tap outside the handle or Back: the edit mode closes. */
    data object Done : HomeBlockEvent

    /** The block was let go or stepped to [offsetDp] from its default place; it is stored. */
    data class Moved(val offsetDp: Int) : HomeBlockEvent

    /** The reset button: the block returns to its default place. */
    data object Reset : HomeBlockEvent
}
