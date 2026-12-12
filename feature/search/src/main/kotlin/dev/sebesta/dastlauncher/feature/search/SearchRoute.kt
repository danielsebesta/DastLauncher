package dev.sebesta.dastlauncher.feature.search

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Search with its view model: the entry that a navigation host shows. Focus goes to the field and the keyboard opens
 * as soon as it is on screen; Back closes search. A permission card's Allow reaches the system dialog from here,
 * because only a screen can show one (section 3).
 *
 * @param initialText the character a hardware key typed on home before search opened, empty when it was not a key
 *   (rule 1). The last search's text comes back on its own when it is younger than thirty seconds (rule 5).
 * @param onClose called once when search should leave the screen: after a result opened, or on Back and the back arrow.
 */
@Composable
fun SearchRoute(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    initialText: String = "",
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(initialText) { viewModel.onEvent(SearchEvent.Opened(initialText)) }
    BackHandler { viewModel.onEvent(SearchEvent.CloseRequested) }
    val latestOnClose by rememberUpdatedState(onClose)
    LaunchedEffect(uiState.closeRequested) {
        if (uiState.closeRequested) {
            latestOnClose()
            viewModel.onEvent(SearchEvent.CloseHandled)
        }
    }

    val permissionRequest = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        viewModel.onEvent(SearchEvent.PermissionAnswered)
    }
    LaunchedEffect(uiState.permissionToAsk) {
        uiState.permissionToAsk?.let(permissionRequest::launch)
    }
    // The user can grant or take away a permission in the device settings while search stays open.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onEvent(SearchEvent.Resumed) }

    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(focusRequester) {
        focusRequester.requestFocus()
        keyboard?.show()
    }

    SearchScreen(state = uiState, onEvent = viewModel::onEvent, modifier = modifier, focusRequester = focusRequester)
}
