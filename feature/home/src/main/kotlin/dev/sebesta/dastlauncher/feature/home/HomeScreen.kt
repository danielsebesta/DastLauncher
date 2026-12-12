package dev.sebesta.dastlauncher.feature.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.ThumbSide
import dev.sebesta.dastlauncher.feature.home.list.ListLayerState
import dev.sebesta.dastlauncher.feature.home.ui.AppOptionsSheet
import dev.sebesta.dastlauncher.feature.home.ui.HomeContent
import dev.sebesta.dastlauncher.feature.home.ui.onWallpaper

private const val PREVIEW_SECTION = 3

@Composable
fun HomeScreen(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHost = remember { SnackbarHostState() }
    Box(modifier.fillMaxSize()) {
        when (state) {
            HomeUiState.Loading -> LoadingContent()

            HomeUiState.Failed -> FailedContent(onRetry = { onEvent(HomeEvent.RetryRequested) })

            is HomeUiState.Ready -> {
                HomeContent(state, onEvent)
                state.optionsFor?.let { app ->
                    AppOptionsSheet(
                        app = app,
                        onOpen = {
                            onEvent(HomeEvent.AppOptionsDismissed)
                            onEvent(HomeEvent.AppLaunchRequested(app, bounds = null))
                        },
                        onFavouriteChange = { favourite -> onEvent(HomeEvent.FavouriteChanged(app, favourite)) },
                        onAppInfo = { onEvent(HomeEvent.AppInfoRequested(app)) },
                        onDismiss = { onEvent(HomeEvent.AppOptionsDismissed) },
                    )
                }
                MessageHost(state.message, snackbarHost, onDismiss = { onEvent(HomeEvent.MessageShown) })
            }
        }
        SnackbarHost(snackbarHost, Modifier.align(Alignment.BottomCenter).safeDrawingPadding())
    }
}

@Composable
private fun MessageHost(message: HomeMessage?, host: SnackbarHostState, onDismiss: () -> Unit) {
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val text = when (message) {
        is HomeMessage.AppUnavailable -> stringResource(R.string.home_app_unavailable, message.label)
        null -> null
    }
    LaunchedEffect(message) {
        if (text != null) {
            host.showSnackbar(text)
            currentOnDismiss()
        }
    }
}

@Composable
private fun LoadingContent() {
    val description = stringResource(R.string.home_loading)
    Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(Modifier.semantics { contentDescription = description })
    }
}

@Composable
private fun FailedContent(onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.home_error_title),
                style = MaterialTheme.typography.titleMedium,
                color = onWallpaper(),
                textAlign = TextAlign.Center,
            )
            Button(onClick = onRetry, modifier = Modifier.padding(top = 16.dp)) {
                Text(stringResource(R.string.home_error_retry))
            }
        }
    }
}

private fun previewReady(
    layer: ListLayerState = ListLayerState.Home,
    thumbSide: ThumbSide = ThumbSide.Right,
) = HomeUiState.Ready(
    favourites = PreviewData.favourites,
    sections = PreviewData.sections,
    layer = layer,
    preferences = dev.sebesta.dastlauncher.feature.home.data.HomePreferences(thumbSide = thumbSide),
)

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun HomeScreenPreview() {
    DastLauncherTheme { HomeScreen(previewReady(), onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun HomeScreenLeftThumbPreview() {
    DastLauncherTheme { HomeScreen(previewReady(thumbSide = ThumbSide.Left), onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun HomeScreenListPreview() {
    DastLauncherTheme { HomeScreen(previewReady(layer = ListLayerState.Parked(PREVIEW_SECTION)), onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun HomeScreenEmptyFavouritesPreview() {
    DastLauncherTheme { HomeScreen(previewReady().copy(favourites = emptyList()), onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun HomeScreenLoadingPreview() {
    DastLauncherTheme { HomeScreen(HomeUiState.Loading, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun HomeScreenFailedPreview() {
    DastLauncherTheme { HomeScreen(HomeUiState.Failed, onEvent = {}) }
}
