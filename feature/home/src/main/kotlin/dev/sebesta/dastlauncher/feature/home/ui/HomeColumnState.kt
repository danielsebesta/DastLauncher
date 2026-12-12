package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.column.ColumnEffect
import dev.sebesta.dastlauncher.feature.home.column.ColumnInput
import dev.sebesta.dastlauncher.feature.home.column.ColumnPosition
import dev.sebesta.dastlauncher.feature.home.column.ColumnPositionMachine
import dev.sebesta.dastlauncher.feature.home.column.scrubbedEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * The home column's scroll position and everything the rail does to it. Moves are immediate: a rail selection shows
 * its section in the first frame after the touch (spec rules 8 and 25); only the return to rest is animated.
 */
@Stable
internal class HomeColumnState(
    val listState: LazyListState,
    private val scope: CoroutineScope,
) {
    /** The index of the first item of each rail entry, entry 0 being the favourites at the start of the column. */
    var entryItemIndexes: List<Int> = listOf(0)

    var reducedMotion = false
    var maskWhileScrubbing = true

    /** 1 while the others are masked, back to 0 as they fade in after a scrub (spec rule 31). */
    val mask = Animatable(0f)

    private var position by mutableStateOf<ColumnPosition>(ColumnPosition.Free)

    /** The entry scrubbed last; kept after the finger lifts so it stays visible while the others fade back in. */
    var lastScrubbedEntry by mutableStateOf<Int?>(null)
        private set

    private var remembered = ScrollPosition(0, 0)

    val scrubbedEntry: Int? get() = position.scrubbedEntry

    val masked: Boolean get() = maskWhileScrubbing && scrubbedEntry != null

    val atRest: Boolean by derivedStateOf {
        listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
    }

    /**
     * How far the column is scrolled from rest, in pixels, for what moves with it, like the header. Once the first item
     * has left the screen, everything above has gone too, and this is infinite.
     */
    val scrolledFromRest: Float
        get() = if (listState.firstVisibleItemIndex == 0) {
            listState.firstVisibleItemScrollOffset.toFloat()
        } else {
            Float.POSITIVE_INFINITY
        }

    /** The rail entry the column shows now: the last one whose first item is at or above the top of the column. */
    val shownEntry: Int by derivedStateOf {
        val first = listState.firstVisibleItemIndex
        entryItemIndexes.indexOfLast { it <= first }.coerceAtLeast(0)
    }

    fun onSelected(entry: Int) = apply(ColumnInput.Selected(entry))

    fun onReleased() = apply(ColumnInput.Released)

    fun onCancelled() = apply(ColumnInput.Cancelled)

    fun returnToRest(animated: Boolean = true) = apply(ColumnInput.ReturnedToRest, animated)

    /** A jump with no finger on the rail: the accessibility action, a key or a set-progress request. */
    fun jumpTo(entry: Int) = apply(ColumnInput.OpenedAt(entry))

    private fun apply(input: ColumnInput, animated: Boolean = true) {
        val transition = ColumnPositionMachine.reduce(position, input)
        position = transition.position
        position.scrubbedEntry?.let { lastScrubbedEntry = it }
        transition.effects.forEach { carryOut(it, animated && !reducedMotion) }
    }

    private fun carryOut(effect: ColumnEffect, animated: Boolean) {
        when (effect) {
            ColumnEffect.RememberPosition ->
                remembered = ScrollPosition(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset)

            is ColumnEffect.ShowEntry -> {
                val item = entryItemIndexes.getOrElse(effect.entry) { entryItemIndexes.last() }
                listState.requestScrollToItem(item)
            }

            ColumnEffect.RestorePosition -> listState.requestScrollToItem(remembered.item, remembered.offset)

            ColumnEffect.ReturnToRest -> scope.launch {
                if (animated) listState.animateScrollToItem(0) else listState.scrollToItem(0)
            }
        }
    }

    private data class ScrollPosition(val item: Int, val offset: Int)
}

@Composable
internal fun rememberHomeColumnState(
    state: HomeUiState.Ready,
    entryItemIndexes: List<Int>,
    reducedMotion: Boolean,
): HomeColumnState {
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val column = remember { HomeColumnState(listState, scope) }
    column.entryItemIndexes = entryItemIndexes
    column.reducedMotion = reducedMotion
    column.maskWhileScrubbing = state.preferences.maskWhileScrubbing

    val effectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    LaunchedEffect(column.masked, reducedMotion) {
        when {
            column.masked -> column.mask.snapTo(1f)
            reducedMotion -> column.mask.snapTo(0f)
            else -> column.mask.animateTo(0f, effectsSpec)
        }
    }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(state.restRequests) {
        column.returnToRest(animated = lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
    }
    return column
}

/**
 * The first item of each rail entry, for a column that starts with [leadingItems] cards and then [favouriteCount]
 * favourites (spec rules 4 and 13). The home entry is the start of the column.
 */
internal fun entryItemIndexes(leadingItems: Int, favouriteCount: Int, sections: List<AppSection>): List<Int> {
    val firstSection = leadingItems + favouritesItemCount(favouriteCount) + 1
    var next = firstSection
    return listOf(0) + sections.map { section -> next.also { next += 1 + section.entries.size } }
}

/** With no favourites the column starts with one line of text instead. */
internal fun favouritesItemCount(favouriteCount: Int): Int = maxOf(favouriteCount, 1)
