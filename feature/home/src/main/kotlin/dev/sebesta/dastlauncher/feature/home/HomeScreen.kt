package dev.sebesta.dastlauncher.feature.home

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.component.DastLoadingIndicator
import dev.sebesta.dastlauncher.core.designsystem.component.EmptyState
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.core.designsystem.motion.AnimatedStateContent
import dev.sebesta.dastlauncher.core.designsystem.motion.RetainedAnimatedVisibility
import dev.sebesta.dastlauncher.core.designsystem.motion.SPATIAL_OVERLAY_SCALE
import dev.sebesta.dastlauncher.core.designsystem.motion.SPATIAL_PHASE_SCALE
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialFadeIn
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialFadeOut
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
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    Box(modifier.fillMaxSize()) {
        AnimatedStateContent(
            state = state,
            key = { value ->
                when (value) {
                    HomeUiState.Loading -> HomePhase.Loading
                    HomeUiState.Unavailable -> HomePhase.Unavailable
                    is HomeUiState.Ready -> HomePhase.Ready
                }
            },
            transitionSpec = {
                // Cold start shows the apps the moment they exist; a fade here would only delay them.
                if (initialState == HomePhase.Loading && targetState == HomePhase.Ready) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    // Every other phase change settles spatially as well as fading, so it never reads as a cut.
                    spatialFadeIn(effects, spatial, initialScale = SPATIAL_PHASE_SCALE) togetherWith
                        spatialFadeOut(effects, spatial, targetScale = SPATIAL_PHASE_SCALE)
                }
            },
            label = "home screen phase",
        ) { phase, currentState ->
            when (phase) {
                HomePhase.Loading -> LoadingContent()

                HomePhase.Unavailable -> UnavailableContent(onRetry = { onEvent(HomeEvent.RetryRequested) })

                HomePhase.Ready -> {
                    val readyState = currentState as? HomeUiState.Ready ?: return@AnimatedStateContent
                    // Capture locale/screenshot direction before HomeContent forces LTR for the thumb edge, then
                    // re-apply it around sheets so Rtl goldens and RTL languages flip the overlays.
                    val overlayDirection = LocalLayoutDirection.current
                    val popupOpen = readyState.rowPopup != null
                    HomeContent(
                        readyState,
                        onEvent,
                        modifier = if (popupOpen) Modifier.clearAndSetSemantics {} else Modifier,
                        header = header,
                        widget = widget,
                        setupCards = setupCards,
                    )
                    PopupFallbackTick(readyState.popupFallbacks)
                    HomeReadyOverlays(
                        readyState = readyState,
                        overlayDirection = overlayDirection,
                        onEvent = onEvent,
                        popupWidgets = popupWidgets,
                        loadIconPackPreview = loadIconPackPreview,
                        loadShortcutIcon = loadShortcutIcon,
                    )
                    MessageHost(readyState.message, snackbarHost, onDismiss = { onEvent(HomeEvent.MessageShown) })
                }
            }
        }
        SnackbarHost(snackbarHost, Modifier.align(Alignment.BottomCenter).safeDrawingPadding())
    }
}

@Composable
private fun HomeReadyOverlays(
    readyState: HomeUiState.Ready,
    overlayDirection: LayoutDirection,
    onEvent: (HomeEvent) -> Unit,
    popupWidgets: PopupWidgets?,
    loadIconPackPreview: (suspend (String) -> Drawable?)?,
    loadShortcutIcon: (suspend (AppEntry, String, Int) -> Bitmap?)?,
) {
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    CompositionLocalProvider(LocalLayoutDirection provides overlayDirection) {
        RowPopupHost(
            popup = readyState.rowPopup,
            onEvent = onEvent,
            popupWidgets = popupWidgets,
            loadShortcutIcon = loadShortcutIcon,
        )
        HomeFolderSheet(
            content = readyState.folderSheet,
            thumbSide = readyState.preferences.thumbSide,
            onEvent = onEvent,
            popupWidgets = popupWidgets,
        )
        readyState.optionsFor?.let { options ->
            HomeAppSheet(
                options = options,
                thumbSide = readyState.preferences.thumbSide,
                notificationAccessGranted = readyState.notificationAccessGranted,
                onEvent = onEvent,
                popupWidgets = popupWidgets,
                loadIconPackPreview = loadIconPackPreview,
                loadShortcutIcon = loadShortcutIcon,
            )
        }
        readyState.pausedPrompt?.let { app ->
            PausedWorkDialog(
                app = app,
                onTurnOn = { onEvent(HomeEvent.PausedPromptConfirmed) },
                onDismiss = { onEvent(HomeEvent.PausedPromptDismissed) },
            )
        }
        RetainedAnimatedVisibility(
            value = readyState.breakerPause,
            enter = spatialFadeIn(effects, spatial, initialScale = SPATIAL_OVERLAY_SCALE),
            exit = spatialFadeOut(effects, spatial, targetScale = SPATIAL_OVERLAY_SCALE),
            label = "usage breaker pause",
        ) { pause ->
            UsageBreakerPause(
                appLabel = pause.appLabel,
                pauseLength = readyState.breakerPauseLength,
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
}

private enum class HomePhase {
    Loading,
    Unavailable,
    Ready,
}

@Composable
private fun MessageHost(message: HomeMessage?, host: SnackbarHostState, onDismiss: () -> Unit) {
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val currentHaptics by rememberUpdatedState(rememberDastHaptics())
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
            // Every message here is the platform refusing an action, so it takes the error pattern: the
            // refusal is felt even when the snackbar lands outside the user's gaze.
            currentHaptics.perform(DastHaptic.Error)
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
            DastLoadingIndicator(contentDescription = description)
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
            announce = true,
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
