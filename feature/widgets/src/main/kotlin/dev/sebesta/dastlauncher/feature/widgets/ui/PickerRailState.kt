package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.util.lerp
import dev.sebesta.dastlauncher.core.ui.rail.RailController
import dev.sebesta.dastlauncher.core.ui.rail.RailTokens

@Stable
internal class PickerRailState(private val listState: LazyListState, private val firstIndexes: List<Int>) :
    RailController.Listener {
    var controller: RailController? by mutableStateOf(null)

    private var jumpedTo: Int? by mutableStateOf(null)

    private var beforeTouch: Pair<Int, Int>? = null

    val shownSection: Int by derivedStateOf { jumpedTo ?: sectionOf(listState.firstVisibleItemIndex) }

    fun sectionOf(item: Int): Int = firstIndexes.indexOfLast { it <= item }.coerceAtLeast(0)

    fun alphaOf(section: Int): Float {
        val rail = controller ?: return 1f
        if (section == rail.selectedEntry.intValue) return 1f
        return lerp(1f, RailTokens.DIMMED_ALPHA, rail.strength.value.coerceIn(0f, 1f))
    }

    fun jumpTo(section: Int) {
        jumpedTo = section
        firstIndexes.getOrNull(section)?.let(listState::requestScrollToItem)
    }

    fun onDragged() {
        jumpedTo = null
    }

    override fun onSelected(entry: Int) {
        if (beforeTouch == null) {
            beforeTouch = listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }
        jumpTo(entry)
    }

    override fun onReleased(entry: Int, launchHighlighted: Boolean) {
        beforeTouch = null
    }

    override fun onCancelled() {
        beforeTouch?.let { (item, offset) -> listState.requestScrollToItem(item, offset) }
        beforeTouch = null
        jumpedTo = null
    }

    override fun onChoosingChanged(choosing: Boolean) = Unit
}

@Composable
internal fun rememberPickerRailState(listState: LazyListState, firstIndexes: List<Int>): PickerRailState {
    val state = remember(listState, firstIndexes) { PickerRailState(listState, firstIndexes) }
    LaunchedEffect(state) {
        listState.interactionSource.interactions.collect { if (it is DragInteraction.Start) state.onDragged() }
    }
    return state
}
