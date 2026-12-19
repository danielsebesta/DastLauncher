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

    var dragging = false
        private set

    var targetIndex = fromIndex
        private set

    var displacementY = 0f
        private set

    private var finished = false

    fun onDrag(totalDisplacementY: Float): Int {
        check(!finished) { "A finished drag takes no more movement." }
        displacementY = totalDisplacementY
        if (abs(totalDisplacementY) > armThreshold) dragging = true
        targetIndex = targetFor(totalDisplacementY)
        return targetIndex
    }

    fun draggedTranslationY(): Float {
        val wantedTop = topOf(fromIndex) + displacementY
        return wantedTop - previewTopOf(targetIndex)
    }

    fun commit(): Pair<Int, Int>? {
        if (finished) return null
        finished = true
        return if (dragging && targetIndex != fromIndex) fromIndex to targetIndex else null
    }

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
