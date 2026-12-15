package dev.sebesta.dastlauncher.feature.home

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.EmptyState
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
import dev.sebesta.dastlauncher.feature.home.PopupWidgets
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.ui.HomeAppSheet
import dev.sebesta.dastlauncher.feature.home.ui.HomeContent
import dev.sebesta.dastlauncher.feature.home.ui.HomeFolderSheet
import dev.sebesta.dastlauncher.feature.home.ui.PausedWorkDialog
import dev.sebesta.dastlauncher.feature.home.ui.PopupFallbackTick
import dev.sebesta.dastlauncher.feature.home.ui.RowPopupHost
import dev.sebesta.dastlauncher.feature.usagebreaker.UsageBreakerEvent
import dev.sebesta.dastlauncher.feature.usagebreaker.UsageBreakerPause

@Composable
fun HomeScreen(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
    header: @Composable () -> Unit = {},
    widget: (@Composable (WidgetSlotState) -> Unit)? = null,
    setupCards: (@Composable () -> Unit)? = null,
    popupWidgets: PopupWidgets? = null,
    loadIconPackPreview: (suspend (String) -> Drawable?)? = null,
    loadShortcutIcon: (suspend (AppEntry, String, Int) -> Bitmap?)? = null,
) {
    val snackbarHost = remember { SnackbarHostState() }
    Box(modifier.fillMaxSize()) {
        when (state) {
            HomeUiState.Loading -> LoadingContent()

            HomeUiState.Unavailable -> UnavailableContent(onRetry = { onEvent(HomeEvent.RetryRequested) })

            is HomeUiState.Ready -> {
                // Capture locale/screenshot direction before HomeContent forces LTR for the thumb edge, then
                // re-apply it around sheets so Rtl goldens and RTL languages flip the overlays.
                val overlayDirection = LocalLayoutDirection.current
                HomeContent(state, onEvent, header = header, widget = widget, setupCards = setupCards)
                PopupFallbackTick(state.popupFallbacks)
                CompositionLocalProvider(LocalLayoutDirection provides overlayDirection) {
                    state.rowPopup?.let {
                        RowPopupHost(it, onEvent, popupWidgets = popupWidgets, loadShortcutIcon = loadShortcutIcon)
                    }
                    state.folderSheet?.let {
                        HomeFolderSheet(it, state.preferences.thumbSide, onEvent, popupWidgets = popupWidgets)
                    }
                    state.optionsFor?.let { options ->
                        HomeAppSheet(
                            options = options,
                            thumbSide = state.preferences.thumbSide,
                            notificationAccessGranted = state.notificationAccessGranted,
                            onEvent = onEvent,
                            popupWidgets = popupWidgets,
                            loadIconPackPreview = loadIconPackPreview,
                            loadShortcutIcon = loadShortcutIcon,
                        )
                    }
                    state.pausedPrompt?.let { app ->
                        PausedWorkDialog(
                            app = app,
                            onTurnOn = { onEvent(HomeEvent.PausedPromptConfirmed) },
                            onDismiss = { onEvent(HomeEvent.PausedPromptDismissed) },
                        )
                    }
                    state.breakerPause?.let { pause ->
                        UsageBreakerPause(
                            appLabel = pause.appLabel,
                            pauseLength = state.breakerPauseLength,
                            onEvent = { event ->
                                onEvent(
                                    when (event) {
                                        UsageBreakerEvent.OpenAnyway -> HomeEvent.UsageBreakerOpenAnyway
                                        UsageBreakerEvent.NotNow -> HomeEvent.UsageBreakerNotNow
                                    },
                                )
                            },
                        )
                    }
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
        HomeMessage.NotificationShadeUnavailable -> stringResource(R.string.home_notification_shade_unavailable)
        HomeMessage.QuickSettingsUnavailable -> stringResource(R.string.home_quick_settings_unavailable)
        HomeMessage.ScreenLockUnavailable -> stringResource(R.string.home_screen_lock_unavailable)
        HomeMessage.CameraUnavailable -> stringResource(R.string.home_camera_unavailable)
        HomeMessage.FlashlightUnavailable -> stringResource(R.string.home_flashlight_unavailable)
        HomeMessage.SystemAppUnavailable -> stringResource(R.string.home_system_app_unavailable)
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
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            EmptyState(title = description)
        }
    }
}

@Composable
private fun UnavailableContent(onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.Center) {
        EmptyState(
            title = stringResource(R.string.home_error_title),
            actionLabel = stringResource(R.string.home_error_retry),
            onAction = onRetry,
        )
    }
}

private fun previewReady(thumbSide: ThumbSide = ThumbSide.Right) = HomeUiState.Ready(
    favouriteItems = PreviewData.favouriteItemsWithFolder,
    sections = PreviewData.sections,
    workApps = WorkApps(isPaused = false, canPause = true),
    preferences = HomePreferences(thumbSide = thumbSide),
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
private fun HomeScreenEmptyFavouritesPreview() {
    DastLauncherTheme { HomeScreen(previewReady().copy(favouriteItems = emptyList()), onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun HomeScreenLoadingPreview() {
    DastLauncherTheme { HomeScreen(HomeUiState.Loading, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun HomeScreenUnavailablePreview() {
    DastLauncherTheme { HomeScreen(HomeUiState.Unavailable, onEvent = {}) }
}
