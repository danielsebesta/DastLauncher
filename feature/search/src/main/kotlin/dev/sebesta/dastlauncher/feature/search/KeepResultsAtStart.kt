package dev.sebesta.dastlauncher.feature.search

import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.filterIsInstance

@Composable
internal fun KeepResultsAtStart(listState: LazyListState, text: String, results: Any?) {
    var dragged by remember(listState, text) { mutableStateOf(false) }
    val shown = remember(listState) { ShownResults() }
    SideEffect {
        val isNew = shown.text != text || shown.results != results
        shown.text = text
        shown.results = results
        if (isNew && !dragged) listState.requestScrollToItem(0)
    }
    LaunchedEffect(listState, text) {
        listState.interactionSource.interactions.filterIsInstance<DragInteraction.Start>().collect { dragged = true }
    }
    LaunchedEffect(listState, text) {
        snapshotFlow { listState.layoutInfo.viewportSize.height }.collect {
            val atStart = listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
            if (!dragged && !atStart) listState.scrollToItem(0)
        }
    }
}

private class ShownResults {
    var text: String? = null
    var results: Any? = null
}
