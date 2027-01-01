@file:Suppress("TooManyFunctions")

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
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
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
import dev.sebesta.dastlauncher.core.designsystem.component.DastSnackbarHost
import dev.sebesta.dastlauncher.core.designsystem.component.EmptyState
import dev.sebesta.dastlauncher.core.designsystem.component.RetainedSheet
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.core.designsystem.motion.AnimatedStateContent
import dev.sebesta.dastlauncher.core.designsystem.motion.RetainedAnimatedVisibility
import dev.sebesta.dastlauncher.core.designsystem.motion.SPATIAL_OVERLAY_SCALE
import dev.sebesta.dastlauncher.core.designsystem.motion.SPATIAL_PHASE_SCALE
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialFadeIn
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialFadeOut
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.OverlayScrim
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.model.UndoAnnouncementKind
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
import dev.sebesta.dastlauncher.core.ui.modes.color
import dev.sebesta.dastlauncher.feature.home.PopupWidgets
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.returning.ReturnLayer
import dev.sebesta.dastlauncher.feature.home.ui.HomeAppSheet
import dev.sebesta.dastlauncher.feature.home.ui.HomeContent
import dev.sebesta.dastlauncher.feature.home.ui.HomeFolderSheet
import dev.sebesta.dastlauncher.feature.home.ui.HomeShortcutSheet
import dev.sebesta.dastlauncher.feature.home.ui.PausedWorkDialog
import dev.sebesta.dastlauncher.feature.home.ui.RowPopupHost
import dev.sebesta.dastlauncher.feature.home.ui.leavesUnder
import dev.sebesta.dastlauncher.feature.usagebreaker.UsageBreakerEvent
import dev.sebesta.dastlauncher.feature.usagebreaker.UsageBreakerPause
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
@Suppress("LongMethod")
internal fun HomeScreen(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
    header: @Composable () -> Unit = {},
    widget: (@Composable (WidgetSlotState) -> Unit)? = null,
    setupCards: (@Composable () -> Unit)? = null,
    popupWidgets: PopupWidgets? = null,
    loadIconPackPreview: (suspend (String) -> Drawable?)? = null,
    loadShortcutIcon: (suspend (AppEntry, String, Int) -> Bitmap?)? = null,
    loadShortcutRowIcon: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)? = null,
    covered: Boolean = false,
    returnLayer: () -> ReturnLayer = { ReturnLayer.Home },
    searchTransition: HomeSearchTransition? = null,
) {
    val snackbarHost = remember { SnackbarHostState() }
    val cover = { searchTransition?.shownProgress() ?: 0f }
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val color = (state as? HomeUiState.Ready)?.modeSwitcher?.background?.color()
    HomeModeSurface(color, modifier.fillMaxSize()) {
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
                if (initialState == HomePhase.Loading) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    spatialFadeIn(effects, spatial, initialScale = SPATIAL_PHASE_SCALE) togetherWith
                        spatialFadeOut(effects, spatial, targetScale = SPATIAL_PHASE_SCALE)
                }
            },
            label = "home screen phase",
        ) { phase, currentState ->
            when (phase) {
                HomePhase.Loading -> Covered(cover) { LoadingContent() }

                HomePhase.Unavailable -> Covered(cover) {
                    UnavailableContent(onRetry = { onEvent(HomeEvent.RetryRequested) })
                }

                HomePhase.Ready -> {
                    val readyState = currentState as? HomeUiState.Ready ?: return@AnimatedStateContent
                    val overlayDirection = LocalLayoutDirection.current
                    val popupOpen = readyState.rowPopup != null
                    HomeContent(
                        readyState,
                        onEvent,
                        modifier = if (popupOpen) Modifier.clearAndSetSemantics {} else Modifier,
                        header = header,
                        widget = widget,
                        setupCards = setupCards,
                        loadShortcutRowIcon = loadShortcutRowIcon,
                        covered = covered,
                        returnLayer = returnLayer,
                        searchTransition = searchTransition,
                    )
                    Box(Modifier.fillMaxSize().leavesUnder(cover)) {
                        HomeReadyOverlays(
                            readyState = readyState,
                            overlayDirection = overlayDirection,
                            onEvent = onEvent,
                            popupWidgets = popupWidgets,
                            loadIconPackPreview = loadIconPackPreview,
                            loadShortcutIcon = loadShortcutIcon,
                            loadShortcutRowIcon = loadShortcutRowIcon,
                        )
                        MessageHost(
                            readyState.message,
                            snackbarHost,
                            onDismiss = { onEvent(HomeEvent.MessageShown) },
                            onEvent = onEvent,
                        )
                    }
                }
            }
        }
        DastSnackbarHost(
            snackbarHost,
            Modifier.align(Alignment.BottomCenter).leavesUnder(cover).homeMessagePlacement(),
        )
    }
}

@Composable
private fun Covered(cover: () -> Float, content: @Composable () -> Unit) {
    OverlayScrim(progress = cover)
    Box(Modifier.fillMaxSize().leavesUnder(cover)) { content() }
}

@Composable
@Suppress("LongMethod")
private fun HomeReadyOverlays(
    readyState: HomeUiState.Ready,
    overlayDirection: LayoutDirection,
    onEvent: (HomeEvent) -> Unit,
    popupWidgets: PopupWidgets?,
    loadIconPackPreview: (suspend (String) -> Drawable?)?,
    loadShortcutIcon: (suspend (AppEntry, String, Int) -> Bitmap?)?,
    loadShortcutRowIcon: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)?,
) {
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    CompositionLocalProvider(LocalLayoutDirection provides overlayDirection) {
        HomeFolderSheet(
            content = readyState.folderSheet,
            apps = readyState.folderApps,
            thumbSide = readyState.preferences.thumbSide,
            onEvent = onEvent,
            popupWidgets = popupWidgets,
            gestures = readyState.gestures,
            covered = readyState.rowPopup != null,
            shortcuts = remember(readyState.favouriteItems) { readyState.favouriteItems.folderShortcuts() },
            loadShortcutIcon = loadShortcutRowIcon,
        )
        RowPopupHost(
            popup = readyState.rowPopup,
            onEvent = onEvent,
            overFolder = readyState.folderSheet != null,
            popupWidgets = popupWidgets,
            loadShortcutIcon = loadShortcutIcon,
        )
        RetainedSheet(readyState.shortcutSheet) { shortcutSheet ->
            HomeShortcutSheet(
                state = shortcutSheet,
                thumbSide = readyState.preferences.thumbSide,
                onEvent = onEvent,
                loadShortcutRowIcon = loadShortcutRowIcon,
                loadIconPackPreview = loadIconPackPreview,
            )
        }
        RetainedSheet(readyState.optionsFor) { options ->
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
                reason = pause.reason,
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
@Suppress("CyclomaticComplexMethod", "LongMethod")
private fun MessageHost(
    message: HomeMessage?,
    host: SnackbarHostState,
    onDismiss: () -> Unit,
    onEvent: (HomeEvent) -> Unit,
) {
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val currentOnEvent by rememberUpdatedState(onEvent)
    val currentHaptics by rememberUpdatedState(rememberDastHaptics())
    val text = when (message) {
        is HomeMessage.Undoable -> undoOfferText(message)

        is HomeMessage.Announcement -> undoOfferText(message.kind, message.label, shortcutRemoval = null)

        is HomeMessage.UndoRestored -> undoRestoredText(message.kind, message.label)

        HomeMessage.UndoFailed -> stringResource(R.string.home_undo_restore_failed)

        is HomeMessage.ModeNotice -> when (message.kind) {
            HomeMessage.ModeNotice.Kind.UnknownTag -> stringResource(R.string.home_mode_unknown_tag)

            HomeMessage.ModeNotice.Kind.KeptManualPin ->
                stringResource(R.string.home_mode_pinned, message.modeName.orEmpty())
        }

        is HomeMessage.AppUnavailable -> stringResource(R.string.home_app_unavailable, message.label)

        is HomeMessage.ShortcutDisabled ->
            message.message ?: stringResource(R.string.home_shortcut_unavailable)

        is HomeMessage.ShortcutUnavailable ->
            stringResource(R.string.home_shortcut_no_longer_available, message.label)

        HomeMessage.ShortcutRefused -> stringResource(R.string.home_shortcut_set_as_home)

        is HomeMessage.ShortcutRemovedFromFavourites -> if (message.listed) {
            stringResource(R.string.home_shortcut_still_in_list, message.label)
        } else {
            stringResource(R.string.home_shortcut_removed_from_favourites, message.label)
        }

        is HomeMessage.ShortcutRemovedFromList ->
            stringResource(R.string.home_shortcut_removed_from_list, message.label)

        is HomeMessage.ShortcutRemovedFromFolder ->
            stringResource(R.string.home_shortcut_removed_from_folder, message.label)

        is HomeMessage.ShortcutAddedToFavourites ->
            stringResource(R.string.home_shortcut_added_to_favourites, message.label)

        is HomeMessage.ShortcutPaused -> stringResource(R.string.home_shortcut_paused, message.label)

        HomeMessage.NotificationShadeUnavailable -> stringResource(R.string.home_notification_shade_unavailable)

        HomeMessage.QuickSettingsUnavailable -> stringResource(R.string.home_quick_settings_unavailable)

        HomeMessage.ScreenLockUnavailable -> stringResource(R.string.home_screen_lock_unavailable)

        HomeMessage.CameraUnavailable -> stringResource(R.string.home_camera_unavailable)

        HomeMessage.FlashlightUnavailable -> stringResource(R.string.home_flashlight_unavailable)

        HomeMessage.SystemAppUnavailable -> stringResource(R.string.home_system_app_unavailable)

        null -> null
    }
    val actionLabel = when (message) {
        is HomeMessage.Undoable -> stringResource(R.string.home_undo_action)
        HomeMessage.ShortcutRefused -> stringResource(R.string.home_not_home_set)
        else -> null
    }
    LaunchedEffect(message) {
        if (text == null) return@LaunchedEffect
        if (message is HomeMessage.Undoable) {
            val remainingMs = (message.deadlineElapsedMs - System.nanoTime() / NANOS_PER_MS)
                .coerceAtLeast(0)
            if (remainingMs == 0L) {
                currentOnDismiss()
                return@LaunchedEffect
            }
            val result = coroutineScope {
                val timer = launch {
                    delay(remainingMs)
                    host.currentSnackbarData?.dismiss()
                }
                val shown = host.showSnackbar(
                    text,
                    actionLabel = actionLabel,
                    withDismissAction = message.plan.extendedForAccessibility,
                    duration = SnackbarDuration.Indefinite,
                )
                timer.cancel()
                shown
            }
            when (result) {
                SnackbarResult.ActionPerformed -> currentOnEvent(HomeEvent.UndoTapped)
                SnackbarResult.Dismissed -> currentOnDismiss()
            }
        } else {
            if (actionLabel == null) currentHaptics.perform(DastHaptic.Error)
            val result = host.showSnackbar(text, actionLabel = actionLabel)
            if (result == SnackbarResult.ActionPerformed && message == HomeMessage.ShortcutRefused) {
                currentOnEvent(HomeEvent.SetAsHomeRequested)
            }
            currentOnDismiss()
        }
    }
}

@Composable
private fun undoOfferText(message: HomeMessage.Undoable): String =
    undoOfferText(message.kind, message.label, message.shortcutRemoval)

@Composable
private fun undoOfferText(
    kind: UndoAnnouncementKind,
    label: String,
    shortcutRemoval: ShortcutRemovalKind?,
): String = when (kind) {
    UndoAnnouncementKind.FolderDeleted -> stringResource(R.string.home_undo_folder_deleted, label)

    UndoAnnouncementKind.AppHidden -> stringResource(R.string.home_undo_app_hidden, label)

    UndoAnnouncementKind.FavouriteRemoved ->
        stringResource(R.string.home_undo_favourite_removed, label)

    UndoAnnouncementKind.SuggestionDismissed ->
        stringResource(R.string.home_undo_suggestion_dismissed, label)

    UndoAnnouncementKind.ShortcutRemoved -> when (shortcutRemoval) {
        is ShortcutRemovalKind.FromFavourites -> if (shortcutRemoval.listed) {
            stringResource(R.string.home_shortcut_still_in_list, label)
        } else {
            stringResource(R.string.home_shortcut_removed_from_favourites, label)
        }

        ShortcutRemovalKind.FromList ->
            stringResource(R.string.home_shortcut_removed_from_list, label)

        ShortcutRemovalKind.FromFolder ->
            stringResource(R.string.home_shortcut_removed_from_folder, label)

        null -> stringResource(R.string.home_shortcut_removed_from_favourites, label)
    }

    UndoAnnouncementKind.FolderRestored,
    UndoAnnouncementKind.HiddenLevelRestored,
    UndoAnnouncementKind.FavouriteRestored,
    UndoAnnouncementKind.SuggestionRestored,
    UndoAnnouncementKind.ShortcutRestored,
    -> undoRestoredText(kind, label)
}

@Composable
private fun undoRestoredText(kind: UndoAnnouncementKind, label: String): String = when (kind) {
    UndoAnnouncementKind.FolderRestored -> stringResource(R.string.home_undo_folder_restored, label)

    UndoAnnouncementKind.HiddenLevelRestored ->
        stringResource(R.string.home_undo_hidden_restored, label)

    UndoAnnouncementKind.FavouriteRestored ->
        stringResource(R.string.home_undo_favourite_restored, label)

    UndoAnnouncementKind.SuggestionRestored ->
        stringResource(R.string.home_undo_suggestion_restored, label)

    UndoAnnouncementKind.ShortcutRestored ->
        stringResource(R.string.home_undo_shortcut_restored, label)

    UndoAnnouncementKind.FolderDeleted,
    UndoAnnouncementKind.AppHidden,
    UndoAnnouncementKind.FavouriteRemoved,
    UndoAnnouncementKind.SuggestionDismissed,
    UndoAnnouncementKind.ShortcutRemoved,
    -> undoOfferText(kind, label, shortcutRemoval = null)
}

private const val NANOS_PER_MS = 1_000_000L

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
    sections = PreviewData.homeSections,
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
