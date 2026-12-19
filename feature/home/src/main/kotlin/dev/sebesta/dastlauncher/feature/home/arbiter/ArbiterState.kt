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

    /** The action button, or a card with its own gestures, handles the touch itself. The arbiter only watches. */
    data class ButtonOwned(val pointer: Long) : ArbiterState

    /** The column scrolls. The arbiter only watches. */
    data class ListOwned(val pointer: Long) : ArbiterState

    /** A row follows the finger sideways; [towardThumb] says which edge it is pulled toward, fixed when it starts. */
    data class RowSwipe(
        val pointer: Long,
        val key: String,
        val downX: Float,
        val pull: Float,
        val armed: Boolean,
        val towardThumb: Boolean = true,
    ) : ArbiterState {
        override val consumesTouches: Boolean get() = true
    }

    /**
     * A vertical swipe home owns: up on empty space in the header zone (lifting while [armed] asks for search), or
     * down anywhere at rest (lifting while armed asks for the notification shade).
     */
    data class EmptySpaceSwipe(
        val pointer: Long,
        val downY: Float,
        val armed: Boolean,
        val downward: Boolean = false,
    ) : ArbiterState {
        override val consumesTouches: Boolean get() = true
    }

    /** The finger is on the widget and moves with it. The arbiter only watches, so the widget keeps every touch. */
    data class WidgetOwned(val pointer: Long) : ArbiterState

    /** A long-press on the widget claimed the touch for the options; the widget's own views no longer see it. */
    data class WidgetLongPress(val pointer: Long) : ArbiterState {
        override val consumesTouches: Boolean get() = true
    }

    /**
     * The long-press time passed on a row. On a favourite row the press is only armed: [dragging] turns
     * true once the finger moves vertically beyond the slop, [offsetY] is its total displacement from
     * where it came down, and lifting then commits the drag instead of asking for the sheet.
     */
    data class RowLongPress(
        val pointer: Long,
        val key: String = "",
        val downX: Float = 0f,
        val downY: Float = 0f,
        val favourite: Boolean = false,
        val dragging: Boolean = false,
        val offsetY: Float = 0f,
    ) : ArbiterState {
        override val consumesTouches: Boolean get() = true
    }

    /**
     * The touch moved in a way nobody owns. Nothing reacts until it lifts, so it is hidden from the rows too: a drag
     * that ends over a row must not count as a tap on it (home and rail spec rules 41 and 47).
     */
    data class Unowned(val pointer: Long) : ArbiterState {
        override val consumesTouches: Boolean get() = true
    }
}

internal val ArbiterState.pointer: Long?
    get() = when (this) {
        ArbiterState.Idle -> null
        is ArbiterState.Undecided -> pointer
        is ArbiterState.RailOwned -> pointer
        is ArbiterState.ButtonOwned -> pointer
        is ArbiterState.ListOwned -> pointer
        is ArbiterState.RowSwipe -> pointer
        is ArbiterState.EmptySpaceSwipe -> pointer
        is ArbiterState.RowLongPress -> pointer
        is ArbiterState.WidgetOwned -> pointer
        is ArbiterState.WidgetLongPress -> pointer
        is ArbiterState.Unowned -> pointer
    }

internal fun ArbiterState.Undecided.emptySpaceTapEffects(config: ArbiterConfig): List<ArbiterEffect> {
    val isEmptySpace = target == TouchTarget.Other || target == TouchTarget.Gap
    return if (config.emptySpaceDoubleTapEnabled && config.atRest && isEmptySpace) {
        listOf(ArbiterEffect.EmptySpaceTapped(downX, downY))
    } else {
        emptyList()
    }
}

internal fun ArbiterState.RowLongPress.upEffects(): List<ArbiterEffect> = when {
    !favourite -> emptyList()
    dragging -> listOf(ArbiterEffect.DragCommitted(key, offsetY))
    else -> emptyList()
}
