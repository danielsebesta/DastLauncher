package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.feature.settings.R

@Composable
internal fun FavouritePickerRoute(
    fromOtherLauncher: Boolean,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FavouritePickerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val latestOnDone by rememberUpdatedState(onDone)
    LaunchedEffect(state.isDone) {
        if (state.isDone) {
            latestOnDone()
            viewModel.onEvent(FavouritePickerEvent.DoneHandled)
        }
    }
    FavouritePickerScreen(
        state = state,
        onEvent = viewModel::onEvent,
        text = stringResource(
            if (fromOtherLauncher) R.string.wizard_favourites_other else R.string.onboarding_picker_message,
        ),
        modifier = modifier,
    )
}
