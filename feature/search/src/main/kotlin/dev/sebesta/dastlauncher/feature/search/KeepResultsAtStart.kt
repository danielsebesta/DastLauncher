package dev.sebesta.dastlauncher.feature.search

import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch

@Composable
internal fun KeepResultsAtStart(listState: LazyListState, text: String, leadKey: Any?) {
    val lead by rememberUpdatedState(leadKey)
    LaunchedEffect(listState, text) {
        var dragged = false
        launch {
            listState.interactionSource.interactions.filterIsInstance<DragInteraction.Start>().collect {
                dragged = true
            }
        }
        snapshotFlow { lead to listState.layoutInfo.viewportSize.height }.collect {
            val atStart = listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
            if (!dragged && !atStart) listState.scrollToItem(0)
        }
    }
}
