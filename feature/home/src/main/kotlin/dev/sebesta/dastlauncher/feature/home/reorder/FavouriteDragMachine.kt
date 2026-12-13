/*
 * Copyright (c) 2026 Idan Gazit (Index Launcher) and Branislav Matula (Slate)
 *
 * Adapted from Index Launcher's FavoriteReorderState (the dragged row's centre crossing its siblings'
 * centres to pick the target slot, a local preview order that only a completed drop writes through, and
 * hold-without-drag lifting as a plain long-press) and Slate's HomeList (the same centre-crossing swap
 * with the drag offset kept continuous across a swap). Rewritten as a pure machine over row heights in
 * pixels; no Compose or LazyList state. MIT: see NOTICE.
 */
package dev.sebesta.dastlauncher.feature.home.reorder

import kotlin.math.abs

/**
 * Where a long-pressed favourite row goes while the finger moves (home and rail spec rule 43a).
 *
 * The machine is armed when the long-press time passes on a favourite row ([armThreshold] is the touch
 * slop at that point). Vertical displacement is physical, not thumb-relative: moving the finger down the
 * screen moves the row toward later favourites for both thumb sides, exactly as it would for the row
 * swipe's horizontal axis the thumb side mirrors only that horizontal axis (rule 38). The target slot is
 * the last sibling whose centre the dragged row's centre has crossed (or the first above it when moving
 * up), clamped to the block. Nothing is written anywhere until [commit] returns a move, and it returns
 * one at most once.
 *
 * @property itemCount how many favourites the block holds.
 * @property fromIndex the dragged row's index in the block when the drag armed.
 * @property heights each favourite's height in pixels, in block order.
 * @property armThreshold displacement beyond which the gesture counts as a drag rather than a hold.
 */
internal class FavouriteDragMachine(
    private val itemCount: Int,
    val fromIndex: Int,
    private val heights: List<Float>,
    private val armThreshold: Float,
) {
    init {
        require(itemCount > 0) { "A drag needs at least one favourite." }
        require(fromIndex in 0 until itemCount) { "The dragged row must be inside the block." }
        require(heights.size == itemCount) { "Every favourite needs a height." }
        require(heights.all { it > 0f }) { "Heights must be positive." }
        require(armThreshold >= 0f) { "The arm threshold cannot be negative." }
    }

    /** True once the finger has moved beyond [armThreshold]; before that the gesture is still a hold. */
    var dragging = false
        private set

    /** The slot the dragged row would land in if the finger lifted now. */
    var targetIndex = fromIndex
        private set

    /** The finger's total vertical displacement from where it came down, in pixels. */
    var displacementY = 0f
        private set

    private var finished = false

    /** Feed the finger's total displacement; returns the new [targetIndex]. */
    fun onDrag(totalDisplacementY: Float): Int {
        check(!finished) { "A finished drag takes no more movement." }
        displacementY = totalDisplacementY
        if (abs(totalDisplacementY) > armThreshold) dragging = true
        targetIndex = targetFor(totalDisplacementY)
        return targetIndex
    }

    /**
     * How far the dragged row must be drawn from its preview slot so that it follows the finger: its
     * wanted top (its original top plus the displacement) minus the top of the slot the preview puts it in.
     */
    fun draggedTranslationY(): Float {
        val wantedTop = topOf(fromIndex) + displacementY
        return wantedTop - previewTopOf(targetIndex)
    }

    /**
     * The move to write through, or null when the row never dragged, ended where it started, or this drag
     * was already finished by an earlier commit or a cancel. Exactly one non-null result per drag.
     */
    fun commit(): Pair<Int, Int>? {
        if (finished) return null
        finished = true
        return if (dragging && targetIndex != fromIndex) fromIndex to targetIndex else null
    }

    /** Give the drag up: the original order stands and no move can be committed afterwards. */
    fun cancel() {
        finished = true
        dragging = false
        targetIndex = fromIndex
        displacementY = 0f
    }

    private fun targetFor(dy: Float): Int {
        val centre = centreOf(fromIndex) + dy
        return if (dy > 0f) {
            (fromIndex + 1..lastIndex).lastOrNull { centre > centreOf(it) } ?: fromIndex
        } else {
            (0 until fromIndex).firstOrNull { centre < centreOf(it) } ?: fromIndex
        }
    }

    private val lastIndex: Int get() = itemCount - 1

    private fun topOf(index: Int): Float = heights.subList(0, index).sum()

    private fun centreOf(index: Int): Float = topOf(index) + heights[index] / 2f

    /** The top of slot [target] in the preview order, where the dragged row sits at [targetIndex]. */
    private fun previewTopOf(target: Int): Float {
        val before = (0 until itemCount).filter { it != fromIndex && previewSlotOf(it, target) < target }
        return before.sumOf { heights[it].toDouble() }.toFloat()
    }

    private fun previewSlotOf(index: Int, target: Int): Int = when {
        index == fromIndex -> target
        index < fromIndex && target <= index -> index + 1
        index > fromIndex && target >= index -> index - 1
        else -> index
    }
}
