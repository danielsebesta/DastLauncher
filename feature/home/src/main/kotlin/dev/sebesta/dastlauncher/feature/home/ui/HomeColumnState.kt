package dev.sebesta.dastlauncher.feature.home.ui

import android.os.PowerManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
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
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Stable
@Suppress("TooManyFunctions")
internal class HomeColumnState(
    val listState: LazyGridState,
    private val scope: CoroutineScope,
    initialList: AppListState = AppListState.Closed,
) {
    var entryItemIndexes: List<Int> = listOf(0)

    var reducedMotion = false
    var maskWhileScrubbing by mutableStateOf(true)

    var landingLift = 0

    val mask = Animatable(0f)

    val entrance = Animatable(1f)

    var entranceSpec: AnimationSpec<Float> = spring()

    var azAnimationEnabled = false

    val azTransition = HomeAzTransition(scope)

    private var position by mutableStateOf<ColumnPosition>(ColumnPosition.Free)

    var lastScrubbedEntry by mutableStateOf<Int?>(null)
        private set

    private var remembered = ScrollPosition(0, 0)

    var list by mutableStateOf(initialList)
        private set

    val listOpen: Boolean get() = list.open

    private var listOpenBeforeTouch = false
    private var showTicket = 0

    val scrubbedEntry: Int? get() = position.scrubbedEntry

    val masked: Boolean by derivedStateOf { maskWhileScrubbing && scrubbedEntry != null }

    val maskShare: Float
        get() = when {
            masked -> 1f
            reducedMotion -> 0f
            else -> mask.value
        }

    val coversHome: Boolean by derivedStateOf { listOpen && scrubbedEntry != 0 }

    val showsList: Boolean by derivedStateOf { coversHome && !azTransition.active }

    val scrubbingList: Boolean by derivedStateOf { listOpen && scrubbedEntry != null }

    val atRest: Boolean by derivedStateOf {
        listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
    }

    val scrolledFromRest: Float
        get() = if (listState.firstVisibleItemIndex == 0) {
            listState.firstVisibleItemScrollOffset.toFloat()
        } else {
            Float.POSITIVE_INFINITY
        }

    val shownEntry: Int by derivedStateOf {
        val first = listState.firstVisibleItemIndex
        entryItemIndexes.indexOfLast { it <= first }.coerceAtLeast(0)
    }

    val snapshot: ColumnSnapshot
        get() = ColumnSnapshot(
            list = list,
            lastScrubbedEntry = lastScrubbedEntry,
            itemIndex = listState.firstVisibleItemIndex,
            itemOffset = listState.firstVisibleItemScrollOffset,
        )

    fun onRailTouched() {
        azTransition.cancel()
        listOpenBeforeTouch = listOpen
        list = AppListMachine.reduce(list, AppListInput.RailTouched)
        if (!listOpenBeforeTouch && !reducedMotion) enterList()
    }

    private fun enterList() {
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            entrance.snapTo(0f)
            entrance.animateTo(1f, entranceSpec)
        }
    }

    private fun finishEntrance() {
        scope.launch(start = CoroutineStart.UNDISPATCHED) { entrance.snapTo(1f) }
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

    fun returnToRest(animated: Boolean = true) {
        if (listOpen) {
            if (animated && !reducedMotion && azAnimationEnabled) {
                azTransition.start(::finishClosing)
            } else {
                azTransition.cancel()
                finishClosing()
            }
            return
        }
        azTransition.cancel()
        showTicket++
        list = AppListMachine.reduce(list, AppListInput.ReturnedToRest)
        apply(ColumnInput.ReturnedToRest, animated)
    }

    private fun finishClosing() {
        showTicket++
        list = AppListMachine.reduce(list, AppListInput.ReturnedToRest)
        apply(ColumnInput.ReturnedToRest, animated = false)
    }

    fun restoreSnapshot(snapshot: ColumnSnapshot) {
        azTransition.cancel()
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

    fun jumpTo(entry: Int) {
        if (entry <= 0) {
            returnToRest()
        } else {
            azTransition.cancel()
            finishEntrance()
            list = AppListMachine.reduce(list, AppListInput.JumpedTo(entry))
            apply(ColumnInput.OpenedAt(entry))
        }
    }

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

            ColumnEffect.ReturnToRest -> if (animated) {
                scope.launch { listState.animateScrollToItem(0) }
            } else {
                listState.requestScrollToItem(0, 0)
            }
        }
    }

    fun showItem(item: Int, offset: Int = 0) {
        val ticket = ++showTicket
        listState.requestScrollToItem(item, offset)
        if (item < listState.layoutInfo.totalItemsCount) return
        scope.launch {
            snapshotFlow { listState.layoutInfo.totalItemsCount }.first { it > item }
            val missed = listState.firstVisibleItemIndex < item
            if (ticket == showTicket && missed) listState.requestScrollToItem(item, offset)
        }
    }

    private data class ScrollPosition(val item: Int, val offset: Int)

    companion object {
        fun saver(listState: LazyGridState, scope: CoroutineScope): Saver<HomeColumnState, List<Boolean>> = Saver(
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
    val listState = rememberLazyGridState()
    val column = rememberSaveable(listState, saver = HomeColumnState.saver(listState, scope)) {
        HomeColumnState(listState, scope)
    }
    column.entryItemIndexes = entryItemIndexes
    column.reducedMotion = reducedMotion
    column.maskWhileScrubbing = state.preferences.maskWhileScrubbing

    val effectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    column.azAnimationEnabled = true
    var entranceSpec = effectsSpec
    ExpressiveMotion { entranceSpec = MaterialTheme.motionScheme.slowEffectsSpec() }
    column.entranceSpec = entranceSpec
    var liftSpec = effectsSpec
    ExpressiveMotion { liftSpec = MaterialTheme.motionScheme.defaultEffectsSpec() }
    LaunchedEffect(column.masked, reducedMotion) {
        when {
            column.masked -> column.mask.snapTo(1f)
            reducedMotion -> column.mask.snapTo(0f)
            else -> column.mask.animateTo(0f, liftSpec)
        }
    }

    LaunchedEffect(column) { snapshotFlow { column.atRest }.collect(column::onAtTopChanged) }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val power = LocalContext.current.getSystemService(PowerManager::class.java)
    var servedRestRequests by rememberSaveable { mutableIntStateOf(state.restRequests) }
    LaunchedEffect(state.restRequests) {
        if (state.restRequests == servedRestRequests) return@LaunchedEffect
        servedRestRequests = state.restRequests
        val seen = lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) && power?.isInteractive != false
        column.returnToRest(animated = seen)
    }
    return column
}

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

internal fun privateSpaceHeaderIndex(
    leadingItems: Int,
    favouriteCount: Int,
    sections: List<HomeSection>,
    suggestionCount: Int = 0,
    hasWorkRow: Boolean = false,
): Int {
    val suggestionsHeading = if (suggestionCount > 0) 1 else 0
    val firstSection = leadingItems + favouritesItemCount(favouriteCount) + suggestionsHeading + suggestionCount + 1
    val sectionItems = sections.sumOf { 1 + it.rows.size }
    return firstSection + sectionItems + if (hasWorkRow) 1 else 0
}

internal fun favouritesItemCount(favouriteCount: Int): Int = maxOf(favouriteCount, 1)
