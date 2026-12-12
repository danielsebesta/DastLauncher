package dev.sebesta.dastlauncher.feature.home.arbiter

/** Who owns the touch that is down. Idle means no finger is down. */
internal sealed interface ArbiterState {
    /** True while an owner needs the touch hidden from the rest of the screen. */
    val consumesTouches: Boolean
        get() = false

    data object Idle : ArbiterState

    /** A finger is down on a row or empty space and has not yet shown what it wants. */
    data class Undecided(
        val pointer: Long,
        val downX: Float,
        val downY: Float,
        val target: TouchTarget,
    ) : ArbiterState

    data class RailOwned(val pointer: Long) : ArbiterState {
        override val consumesTouches: Boolean get() = true
    }

    /** The list, or the favourites block, scrolls. The arbiter only watches. */
    data class ListOwned(val pointer: Long) : ArbiterState

    data class RowSwipe(
        val pointer: Long,
        val key: String,
        val downX: Float,
        val inward: Float,
        val armed: Boolean,
    ) : ArbiterState {
        override val consumesTouches: Boolean get() = true
    }

    data class RowLongPress(val pointer: Long) : ArbiterState {
        override val consumesTouches: Boolean get() = true
    }

    /** The touch moved in a way nobody owns. Nothing reacts until it lifts. */
    data class Unowned(val pointer: Long) : ArbiterState
}

internal val ArbiterState.pointer: Long?
    get() = when (this) {
        ArbiterState.Idle -> null
        is ArbiterState.Undecided -> pointer
        is ArbiterState.RailOwned -> pointer
        is ArbiterState.ListOwned -> pointer
        is ArbiterState.RowSwipe -> pointer
        is ArbiterState.RowLongPress -> pointer
        is ArbiterState.Unowned -> pointer
    }
