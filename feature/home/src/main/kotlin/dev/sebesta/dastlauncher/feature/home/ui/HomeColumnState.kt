package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import dev.sebesta.dastlauncher.feature.home.HomeSection
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.applist.AppListInput
import dev.sebesta.dastlauncher.feature.home.applist.AppListMachine
import dev.sebesta.dastlauncher.feature.home.applist.AppListState
import dev.sebesta.dastlauncher.feature.home.column.ColumnEffect
import dev.sebesta.dastlauncher.feature.home.column.ColumnInput
import dev.sebesta.dastlauncher.feature.home.column.ColumnPosition
import dev.sebesta.dastlauncher.feature.home.column.ColumnPositionMachine
import dev.sebesta.dastlauncher.feature.home.column.scrubbedEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * The home column's scroll position and everything the rail does to it. Moves are immediate: a rail selection shows
 * its section in the first frame after the touch (spec rules 8 and 25); only the return to rest is animated.
 */
@Stable
internal class HomeColumnState(
    val listState: LazyListState,
    private val scope: CoroutineScope,
    initialList: AppListState = AppListState.Closed,
) {
    /** The index of the first item of each rail entry, entry 0 being the favourites at the start of the column. */
    var entryItemIndexes: List<Int> = listOf(0)

    var reducedMotion = false
    var maskWhileScrubbing = true

    /**
     * How far past the top line a jumped-to section is scrolled, in pixels, so that in a short window it lands in the
     * upper part of the screen instead of under the tall header's old place (spec rule 31).
     */
    var landingLift = 0

    /** 1 while the others are masked, back to 0 as they fade in after a scrub (spec rule 31). */
    val mask = Animatable(0f)

    /** The column's dip while an open list closes; see [ListCloseFade]. */
    val closeFade = ListCloseFade(scope)

    /**
     * How the column fades when an open list closes, set by the composition. Without one (a column built outside a
     * composition, as in tests) the list closes at once.
     */
    var closeFadeSpec: AnimationSpec<Float>? = null

    private var position by mutableStateOf<ColumnPosition>(ColumnPosition.Free)

    /** The entry scrubbed last; kept after the finger lifts so it stays visible while the others fade back in. */
    var lastScrubbedEntry by mutableStateOf<Int?>(null)
        private set

    private var remembered = ScrollPosition(0, 0)

    /** Whether the A–Z list is open; at rest home shows only the favourites (design brief section 1). */
    var list by mutableStateOf(initialList)
        private set

    val listOpen: Boolean get() = list.open

    private var listOpenBeforeTouch = false
    private var showTicket = 0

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

    /** The column's position before a first rail tap so a double-tap lock can restore it cleanly. */
    val snapshot: ColumnSnapshot
        get() = ColumnSnapshot(
            list = list,
            lastScrubbedEntry = lastScrubbedEntry,
            itemIndex = listState.firstVisibleItemIndex,
            itemOffset = listState.firstVisibleItemScrollOffset,
        )

    /** A finger came down on the rail strip: the list opens before the first selection moves the column. */
    fun onRailTouched() {
        closeFade.cancel()
        listOpenBeforeTouch = listOpen
        list = AppListMachine.reduce(list, AppListInput.RailTouched)
    }

    fun onSelected(entry: Int) = apply(ColumnInput.Selected(entry))

    fun onReleased() {
        val atTop = scrubbedEntry == 0
        apply(ColumnInput.Released)
        list = AppListMachine.reduce(list, AppListInput.RailReleased(atTop))
        if (!listOpen) returnToRest()
    }

    fun onCancelled() {
        apply(ColumnInput.Cancelled)
        if (!listOpenBeforeTouch) returnToRest()
    }

    /** Back, Home or home being stopped: the list closes and the column goes back to its start. */
    fun returnToRest(animated: Boolean = true) {
        val spec = closeFadeSpec?.takeUnless { reducedMotion }
        if (spec != null && animated && listOpen) {
            closeFade.start(spec) { returnToRest(animated = false) }
            return
        }
        closeFade.cancel()

        val wasOpen = listOpen
        showTicket++
        list = AppListMachine.reduce(list, AppListInput.ReturnedToRest)
        // An open list snaps back under its fading scrim; only favourites that overflow the screen scroll home.
        apply(ColumnInput.ReturnedToRest, animated && !wasOpen)
    }

    /** Restores the column after a rail double-tap so tapping the rail twice never leaves the list jumped. */
    fun restoreSnapshot(snapshot: ColumnSnapshot) {
        closeFade.cancel()
        showTicket++
        if (!snapshot.list.open) {
            returnToRest(animated = false)
            return
        }
        list = snapshot.list
        lastScrubbedEntry = snapshot.lastScrubbedEntry
        position = ColumnPosition.Free
        listState.requestScrollToItem(snapshot.itemIndex, snapshot.itemOffset)
    }

    /** A jump with no finger on the rail: the accessibility action, a key or a set-progress request. */
    fun jumpTo(entry: Int) {
        if (entry <= 0) {
            returnToRest()
        } else {
            closeFade.cancel()
            list = AppListMachine.reduce(list, AppListInput.JumpedTo(entry))
            apply(ColumnInput.OpenedAt(entry))
        }
    }

    /** The column reached its start or left it; ignored while a finger is on the rail. */
    fun onAtTopChanged(atTop: Boolean) {
        if (scrubbedEntry == null) list = AppListMachine.reduce(list, AppListInput.ColumnAtTopChanged(atTop))
    }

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

            is ColumnEffect.ShowEntry -> showItem(
                entryItemIndexes.getOrElse(effect.entry) { entryItemIndexes.last() },
                offset = if (effect.entry > 0) landingLift else 0,
            )

            ColumnEffect.RestorePosition -> listState.requestScrollToItem(remembered.item, remembered.offset)

            ColumnEffect.ReturnToRest -> scope.launch {
                if (animated) listState.animateScrollToItem(0) else listState.scrollToItem(0)
            }
        }
    }

    /**
     * Moves the column to [item] in the next frame. The list may have opened in this same touch, so its rows only
     * join the column at the next measure; until then the move waits, and a newer move replaces a waiting one.
     */
    fun showItem(item: Int, offset: Int = 0) {
        val ticket = ++showTicket
        if (item < listState.layoutInfo.totalItemsCount) {
            listState.requestScrollToItem(item, offset)
            return
        }
        scope.launch {
            snapshotFlow { listState.layoutInfo.totalItemsCount }.first { it > item }
            if (ticket == showTicket) listState.requestScrollToItem(item, offset)
        }
    }

    private data class ScrollPosition(val item: Int, val offset: Int)

    companion object {
        /**
         * Keeps whether the list is open across a rotation or process death, next to the list's own saved scroll
         * position, so the two never disagree when home comes back.
         */
        fun saver(listState: LazyListState, scope: CoroutineScope): Saver<HomeColumnState, List<Boolean>> = Saver(
            save = { listOf(it.list.open, it.list.hasLeftTop) },
            restore = { (open, hasLeftTop) -> HomeColumnState(listState, scope, AppListState(open, hasLeftTop)) },
        )
    }
}

internal data class ColumnSnapshot(
    val list: AppListState,
    val lastScrubbedEntry: Int?,
    val itemIndex: Int,
    val itemOffset: Int,
)

@Composable
internal fun rememberHomeColumnState(
    state: HomeUiState.Ready,
    entryItemIndexes: List<Int>,
    reducedMotion: Boolean,
): HomeColumnState {
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val column = rememberSaveable(listState, saver = HomeColumnState.saver(listState, scope)) {
        HomeColumnState(listState, scope)
    }
    column.entryItemIndexes = entryItemIndexes
    column.reducedMotion = reducedMotion
    column.maskWhileScrubbing = state.preferences.maskWhileScrubbing

    val effectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    column.closeFadeSpec = effectsSpec
    LaunchedEffect(column.masked, reducedMotion) {
        when {
            column.masked -> column.mask.snapTo(1f)
            reducedMotion -> column.mask.snapTo(0f)
            else -> column.mask.animateTo(0f, effectsSpec)
        }
    }

    LaunchedEffect(column) { snapshotFlow { column.atRest }.collect(column::onAtTopChanged) }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    // Only a new request returns to rest: the count home is recreated with, after a rotation, is one already served.
    var servedRestRequests by rememberSaveable { mutableIntStateOf(state.restRequests) }
    LaunchedEffect(state.restRequests) {
        if (state.restRequests == servedRestRequests) return@LaunchedEffect
        servedRestRequests = state.restRequests
        column.returnToRest(animated = lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
    }
    return column
}

/**
 * The first item of each rail entry, for a column that starts with [leadingItems] cards, then [favouriteCount]
 * favourites and [suggestionCount] suggestions at their end, under a caption item when any suggestion shows
 * (spec rules 4 and 13, parity H5). The home entry is the start of the column; after the sections come
 * [trailingItemsBeforeSettings] items that have no rail entry — the "DastLauncher" section and the profile rows —
 * and Settings is always last (rule 18).
 */
internal fun entryItemIndexes(
    leadingItems: Int,
    favouriteCount: Int,
    sections: List<HomeSection>,
    suggestionCount: Int = 0,
    trailingItemsBeforeSettings: Int = 0,
): List<Int> {
    val suggestionsHeading = if (suggestionCount > 0) 1 else 0
    val firstSection = leadingItems + favouritesItemCount(favouriteCount) + suggestionsHeading + suggestionCount + 1
    var next = firstSection
    val sectionIndexes = sections.map { section -> next.also { next += 1 + section.rows.size } }
    next += trailingItemsBeforeSettings
    val settingsIndex = next
    return listOf(0) + sectionIndexes + settingsIndex
}

/**
 * The lazy-column index of the private-space header: after the letter sections, the "DastLauncher" section and
 * the work row. The apps under the header follow it, so collapsing them does not move this index.
 */
internal fun privateSpaceHeaderIndex(
    leadingItems: Int,
    favouriteCount: Int,
    sections: List<HomeSection>,
    suggestionCount: Int = 0,
    dastLauncherItems: Int = 0,
    hasWorkRow: Boolean = false,
): Int {
    val suggestionsHeading = if (suggestionCount > 0) 1 else 0
    val firstSection = leadingItems + favouritesItemCount(favouriteCount) + suggestionsHeading + suggestionCount + 1
    val sectionItems = sections.sumOf { 1 + it.rows.size }
    return firstSection + sectionItems + dastLauncherItems + if (hasWorkRow) 1 else 0
}

/** With no favourites the column starts with one line of text instead. */
internal fun favouritesItemCount(favouriteCount: Int): Int = maxOf(favouriteCount, 1)
