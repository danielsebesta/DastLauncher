package dev.sebesta.dastlauncher.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.core.ui.ProvideAppIconLoader
import dev.sebesta.dastlauncher.icons.IconsViewModel

/**
 * The favourites picker with its view model: the app list, the ticks and the write to the favourites store.
 *
 * @param onDone the ticked apps were saved: the first run is over and home shows them.
 * @param onCancel the way back to the Ready screen, on Back and on "Back", with nothing written.
 */
@Composable
fun FavouritePickerRoute(
    onDone: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FavouritePickerViewModel = hiltViewModel(),
    icons: IconsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val latestOnDone by rememberUpdatedState(onDone)
    val latestOnCancel by rememberUpdatedState(onCancel)
    BackHandler { viewModel.onEvent(FavouritePickerEvent.CancelRequested) }
    LaunchedEffect(state.isDone) {
        if (state.isDone) {
            latestOnDone()
            viewModel.onEvent(FavouritePickerEvent.DoneHandled)
        }
    }
    LaunchedEffect(state.isCancelled) {
        if (state.isCancelled) {
            latestOnCancel()
            viewModel.onEvent(FavouritePickerEvent.CancelHandled)
        }
    }

    ProvideAppIconLoader(icons.loader) {
        FavouritePickerScreen(state = state, onEvent = viewModel::onEvent, modifier = modifier)
    }
}
