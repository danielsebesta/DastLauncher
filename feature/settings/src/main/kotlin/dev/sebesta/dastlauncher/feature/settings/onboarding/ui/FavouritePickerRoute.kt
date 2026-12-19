package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
internal fun FavouritePickerRoute(
    onDone: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FavouritePickerViewModel = hiltViewModel(),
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

    FavouritePickerScreen(state = state, onEvent = viewModel::onEvent, modifier = modifier)
}
