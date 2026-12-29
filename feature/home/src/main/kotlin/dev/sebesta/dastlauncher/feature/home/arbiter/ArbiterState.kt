package dev.sebesta.dastlauncher.feature.home.arbiter

internal sealed interface ArbiterState {
    val consumesTouches: Boolean
        get() = false

    data object Idle : ArbiterState

    data class Undecided(
        val pointer: Long,
        val downX: Float,
        val downY: Float,
        val target: TouchTarget,
    ) : ArbiterState

    data class RailOwned(val pointer: Long) : ArbiterState {
        override val consumesTouches: Boolean get() = true
    }

    data class RailWaiting(
        val pointer: Long,
        val downX: Float,
        val downY: Float,
        val x: Float = downX,
        val y: Float = downY,
    ) : ArbiterState {
        override val consumesTouches: Boolean get() = true
    }

    data class RowOrRail(
        val pointer: Long,
        val downX: Float,
        val downY: Float,
        val row: TouchTarget.Row,
    ) : ArbiterState

    data class ButtonOwned(val pointer: Long) : ArbiterState

    data class ListOwned(val pointer: Long) : ArbiterState

    data class RowSwipe(
        val pointer: Long,
        val key: String,
        val downX: Float,
        val pull: Float,
        val armed: Boolean,
        val towardThumb: Boolean = true,
        val opensPopup: Boolean = false,
    ) : ArbiterState {
        override val consumesTouches: Boolean get() = true
    }

    data class EmptySpaceSwipe(
        val pointer: Long,
        val downY: Float,
        val rise: Float = 0f,
        val downward: Boolean = false,
    ) : ArbiterState {
        override val consumesTouches: Boolean get() = true
    }

    data class WidgetOwned(val pointer: Long) : ArbiterState

    data class WidgetLongPress(val pointer: Long) : ArbiterState {
        override val consumesTouches: Boolean get() = true
    }

    data class RowLongPress(
        val pointer: Long,
        val key: String = "",
        val downX: Float = 0f,
        val downY: Float = 0f,
    ) : ArbiterState {
        override val consumesTouches: Boolean get() = true
    }

    data class Unowned(val pointer: Long) : ArbiterState {
        override val consumesTouches: Boolean get() = true
    }
}

internal val ArbiterState.pointer: Long?
    get() = when (this) {
        ArbiterState.Idle -> null
        is ArbiterState.Undecided -> pointer
        is ArbiterState.RailOwned -> pointer
        is ArbiterState.RailWaiting -> pointer
        is ArbiterState.RowOrRail -> pointer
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
    return if (config.atRest && isEmptySpace) {
        listOf(ArbiterEffect.EmptySpaceTapped(downX, downY))
    } else {
        emptyList()
    }
}
