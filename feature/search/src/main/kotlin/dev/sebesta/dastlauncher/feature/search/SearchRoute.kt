package dev.sebesta.dastlauncher.feature.search

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Search with its view model: the entry that a navigation host shows. Focus goes to the field and the keyboard opens
 * as soon as it is on screen; Back closes search.
 *
 * @param onClose called once when search should leave the screen: after a result opened, or on Back and the back arrow.
 */
@Composable
fun SearchRoute(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BackHandler { viewModel.onEvent(SearchEvent.CloseRequested) }
    val latestOnClose by rememberUpdatedState(onClose)
    LaunchedEffect(uiState.closeRequested) {
        if (uiState.closeRequested) {
            latestOnClose()
            viewModel.onEvent(SearchEvent.CloseHandled)
        }
    }

    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(focusRequester) {
        focusRequester.requestFocus()
        keyboard?.show()
    }

    SearchScreen(state = uiState, onEvent = viewModel::onEvent, modifier = modifier, focusRequester = focusRequester)
}
