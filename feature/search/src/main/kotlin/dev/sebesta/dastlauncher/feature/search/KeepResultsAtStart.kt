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

/**
 * Each change of [text] goes back to the best match (rule 7), and the list stays there until the user drags it: a
 * new leading result ([leadKey]) and a change of the room the list has (the keyboard opening, a card shrinking) put
 * the start of the results back in full view next to the field.
 *
 * Why: the results of a text arrive after the text, block by block, and the keyboard resizes the list while they
 * do; on a device the best match ended up clipped under the action chips, or scrolled out of view at 200 % font
 * (final emulator pass, BUG-7). Scrolling by keyboard focus is not a drag and is not undone here, because only a
 * new lead or a new viewport size moves the list.
 */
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
