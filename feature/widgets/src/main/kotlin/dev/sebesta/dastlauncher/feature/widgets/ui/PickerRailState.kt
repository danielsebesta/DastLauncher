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
import dev.sebesta.dastlauncher.core.ui.rail.RailSetup
import dev.sebesta.dastlauncher.core.ui.rail.RailTokens
import dev.sebesta.dastlauncher.feature.widgets.picker.PickerRailSections
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetPickerListModel

@Stable
internal class PickerRailState(
    private val listState: LazyListState,
    private val firstIndexes: List<Int>,
    val sections: PickerRailSections,
) : RailController.Listener {
    var controller: RailController? by mutableStateOf(null)

    private var jumpedTo: Int? by mutableStateOf(null)

    private var beforeTouch: Pair<Int, Int>? = null

    val shownSection: Int by derivedStateOf { jumpedTo ?: sectionOf(listState.firstVisibleItemIndex) }

    val shownEntry: Int get() = sections.entryOf(shownSection)

    fun sectionOf(item: Int): Int = firstIndexes.indexOfLast { it <= item }.coerceAtLeast(0)

    fun alphaOf(section: Int): Float {
        val rail = controller ?: return 1f
        if (section == sections.sectionOf(rail.selectedEntry.intValue)) return 1f
        return lerp(1f, RailTokens.DIMMED_ALPHA, rail.strength.value.coerceIn(0f, 1f))
    }

    fun jumpTo(section: Int) {
        jumpedTo = section
        firstIndexes.getOrNull(section)?.let(listState::requestScrollToItem)
    }

    fun jumpToEntry(entry: Int) = jumpTo(sections.sectionToward(entry, from = shownEntry))

    fun onDragged() {
        jumpedTo = null
    }

    override fun onSelected(entry: Int) {
        if (beforeTouch == null) {
            beforeTouch = listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }
        jumpTo(sections.sectionOf(entry))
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
internal fun rememberPickerRailState(
    model: WidgetPickerListModel,
    listState: LazyListState,
    setup: RailSetup?,
): PickerRailState {
    val state = remember(model, listState, setup?.entries) {
        PickerRailState(
            listState = listState,
            firstIndexes = model.letters.mapNotNull(model::firstIndexFor),
            sections = PickerRailSections(setup?.entries.orEmpty(), model.letters),
        )
    }
    LaunchedEffect(state) {
        listState.interactionSource.interactions.collect { if (it is DragInteraction.Start) state.onDragged() }
    }
    return state
}
