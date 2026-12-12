package dev.sebesta.dastlauncher.feature.search

import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.feature.search.model.FieldPosition
import dev.sebesta.dastlauncher.feature.search.preview.PreviewSearchConditions
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewData
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme
import dev.sebesta.dastlauncher.feature.search.ui.ActionChipsRow
import dev.sebesta.dastlauncher.feature.search.ui.ResultsList
import dev.sebesta.dastlauncher.feature.search.ui.SearchField
import dev.sebesta.dastlauncher.feature.search.ui.text
import kotlinx.coroutines.flow.filterIsInstance

private const val FIELD_ORDER = 0f
private const val CHIPS_ORDER = 1f
private const val RESULTS_ORDER = 2f

/**
 * Search: the field, the action chips and the results, on a surface of their own.
 *
 * The field owns its text while the user types and reports every change, composing text included. [SearchUiState.text]
 * only gives the field its first text.
 *
 * @param focusRequester when given, the caller moves focus to the field, as the route does when search opens.
 */
@Composable
internal fun SearchScreen(
    state: SearchUiState,
    onEvent: (SearchEvent) -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
) {
    val fieldState = rememberTextFieldState(state.text)
    val latestOnEvent by rememberUpdatedState(onEvent)
    LaunchedEffect(fieldState) {
        snapshotFlow { fieldState.text.toString() }.collect { latestOnEvent(SearchEvent.TextChanged(it)) }
    }
    val listState = rememberLazyListState()
    // Each change of the text goes back to the best match (rule 7).
    LaunchedEffect(state.text) { listState.scrollToItem(0) }
    HideKeyboardWhenListIsDragged(listState)
    val snackbarHost = rememberSnackbarHost(state, onEvent)

    Surface(modifier = modifier, color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing).semantics {
                isTraversalGroup = true
            },
        ) {
            val field = Modifier.semantics { traversalIndex = FIELD_ORDER }
            val fieldContent = @Composable {
                SearchField(
                    fieldState = fieldState,
                    onEnter = { onEvent(SearchEvent.EnterPressed) },
                    onClose = { onEvent(SearchEvent.CloseRequested) },
                    modifier = if (focusRequester == null) field else field.focusRequester(focusRequester),
                )
            }
            val chipsContent = @Composable {
                if (state.chips.isNotEmpty()) {
                    ActionChipsRow(
                        chips = state.chips,
                        bestMatchKey = state.bestMatchKey,
                        onClick = { onEvent(SearchEvent.ChipClicked(it)) },
                        modifier = Modifier.semantics { traversalIndex = CHIPS_ORDER },
                    )
                }
            }
            val atBottom = state.fieldPosition == FieldPosition.Bottom
            if (!atBottom) {
                fieldContent()
                chipsContent()
            }
            ResultsList(
                state = state,
                onEvent = onEvent,
                modifier = Modifier.weight(1f).semantics { traversalIndex = RESULTS_ORDER },
                listState = listState,
            )
            SnackbarHost(hostState = snackbarHost)
            if (atBottom) {
                chipsContent()
                fieldContent()
            }
        }
    }
}

@Composable
private fun rememberSnackbarHost(state: SearchUiState, onEvent: (SearchEvent) -> Unit): SnackbarHostState {
    val host = remember { SnackbarHostState() }
    val text = state.message?.text()
    val latestOnEvent by rememberUpdatedState(onEvent)
    LaunchedEffect(state.message) {
        if (text != null) {
            host.showSnackbar(text)
            latestOnEvent(SearchEvent.MessageShown)
        }
    }
    return host
}

/** Scrolling the results hides the keyboard; tapping the field shows it again (rule 7). */
@Composable
private fun HideKeyboardWhenListIsDragged(listState: androidx.compose.foundation.lazy.LazyListState) {
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(listState, keyboard) {
        listState.interactionSource.interactions.filterIsInstance<DragInteraction.Start>().collect { keyboard?.hide() }
    }
}

@PreviewSearchConditions
@Composable
private fun SearchScreenResultsPreview() {
    SearchPreviewTheme { SearchScreen(state = SearchPreviewData.results, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SearchScreenEmptyPreview() {
    SearchPreviewTheme { SearchScreen(state = SearchPreviewData.empty, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SearchScreenSuggestionsPreview() {
    SearchPreviewTheme { SearchScreen(state = SearchPreviewData.suggestions, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SearchScreenCalculationPreview() {
    SearchPreviewTheme { SearchScreen(state = SearchPreviewData.calculation, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SearchScreenNoResultsPreview() {
    SearchPreviewTheme { SearchScreen(state = SearchPreviewData.noResults, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SearchScreenPermissionBannerPreview() {
    SearchPreviewTheme { SearchScreen(state = SearchPreviewData.permissionBanner, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SearchScreenFieldAtTopPreview() {
    SearchPreviewTheme { SearchScreen(state = SearchPreviewData.resultsFieldAtTop, onEvent = {}) }
}
