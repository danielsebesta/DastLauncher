package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.geometry.Rect
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeFolderEvent
import dev.sebesta.dastlauncher.feature.home.HomeShortcut
import dev.sebesta.dastlauncher.feature.home.ShortcutRowIcon
import dev.sebesta.dastlauncher.feature.home.ShortcutSheetOriginState
import dev.sebesta.dastlauncher.feature.home.data.RowNotifications
import kotlin.math.roundToInt

@Immutable
internal data class RowEnvironment(
    val thumbSide: ThumbSide,
    val bounds: RowBoundsRegistry,
    val swipe: RowSwipeState,
    val highlighted: State<RowRef?>,
    val notifications: State<RowNotifications>,
    val onLaunch: (AppEntry, SourceBounds?) -> Unit,
    val onPreviewOpen: (AppEntry, String, SourceBounds?) -> Unit,
    val onPreviewDismiss: (String) -> Unit,
    val onOptions: (AppEntry) -> Unit,
    val onFolder: (Long) -> Unit,
    val onRowPopup: (AppEntry, SourceBounds) -> Unit,
    val showFavouriteLabels: Boolean = true,
    val landsInIcons: Boolean = true,
    val drag: FavouriteDragState = FavouriteDragState(),
    val reorderMode: Boolean = false,
    val favouriteReorder: FavouriteReorder? = null,
    val reducedMotion: Boolean = false,
    val onReorderFavourite: (Int, Int) -> Unit = { _, _ -> },
    val onDismissSuggestion: (AppEntry) -> Unit = {},
    val onRemoveFavourite: (AppEntry) -> Unit = {},
    val onRemoveFavouriteShortcut: (HomeShortcut) -> Unit = {},
    val onShortcutLaunch: (HomeShortcut, SourceBounds?) -> Unit = { _, _ -> },
    val onShortcutOptions: (HomeShortcut, ShortcutSheetOriginState) -> Unit = { _, _ -> },
    val loadShortcutIcon: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)? = null,
    val popupOpen: () -> Boolean = { false },
)

internal fun RowEnvironment.rowInUse(layer: RowLayer, id: String): Boolean =
    highlighted.value == RowRef(layer, id) ||
        (layer == RowLayer.Favourites && drag.draggedKey == id) ||
        swipe.isSwiped(id)

@Immutable
private data class RowEventHandlers(
    val onLaunch: (AppEntry, SourceBounds?) -> Unit,
    val onPreviewOpen: (AppEntry, String, SourceBounds?) -> Unit,
    val onPreviewDismiss: (String) -> Unit,
    val onOptions: (AppEntry) -> Unit,
    val onFolder: (Long) -> Unit,
    val onRowPopup: (AppEntry, SourceBounds) -> Unit,
    val onDismissSuggestion: (AppEntry) -> Unit,
    val onRemoveFavourite: (AppEntry) -> Unit,
    val onRemoveFavouriteShortcut: (HomeShortcut) -> Unit,
    val onShortcutLaunch: (HomeShortcut, SourceBounds?) -> Unit,
    val onShortcutOptions: (HomeShortcut, ShortcutSheetOriginState) -> Unit,
)

@Composable
internal fun rowEnvironment(scene: HomeScene, onEvent: (HomeEvent) -> Unit): RowEnvironment {
    val gestures = scene.gestures
    val handlers = rememberRowEventHandlers(onEvent)
    val thumbSide = scene.state.preferences.thumbSide
    val showFavouriteLabels = scene.state.preferences.showFavouriteLabels
    val reorderMode = scene.state.editingFavourites
    val wrappedNotifications = remember(scene.state.notifications) { RowNotifications(scene.state.notifications) }
    val notifications = rememberUpdatedState(wrappedNotifications)
    val popupOpen = rememberUpdatedState(scene.state.rowPopup != null)
    return remember(
        thumbSide,
        gestures.bounds,
        gestures.swipe,
        gestures.highlightedState,
        notifications,
        showFavouriteLabels,
        reorderMode,
        gestures.drag,
        scene.column.reducedMotion,
        handlers,
        scene.loadShortcutRowIcon,
        popupOpen,
    ) {
        RowEnvironment(
            thumbSide = thumbSide,
            bounds = gestures.bounds,
            swipe = gestures.swipe,
            highlighted = gestures.highlightedState,
            notifications = notifications,
            onLaunch = if (reorderMode) { _, _ -> } else handlers.onLaunch,
            onPreviewOpen = handlers.onPreviewOpen,
            onPreviewDismiss = handlers.onPreviewDismiss,
            onOptions = handlers.onOptions,
            onFolder = if (reorderMode) { _ -> } else handlers.onFolder,
            onRowPopup = handlers.onRowPopup,
            showFavouriteLabels = showFavouriteLabels,
            drag = gestures.drag,
            reorderMode = reorderMode,
            favouriteReorder = gestures.favouriteReorder,
            reducedMotion = scene.column.reducedMotion,
            onReorderFavourite = gestures::reorder,
            onDismissSuggestion = handlers.onDismissSuggestion,
            onRemoveFavourite = handlers.onRemoveFavourite,
            onRemoveFavouriteShortcut = handlers.onRemoveFavouriteShortcut,
            onShortcutLaunch = if (reorderMode) { _, _ -> } else handlers.onShortcutLaunch,
            onShortcutOptions = handlers.onShortcutOptions,
            loadShortcutIcon = scene.loadShortcutRowIcon,
            popupOpen = { popupOpen.value },
        )
    }
}

@Composable
private fun rememberRowEventHandlers(onEvent: (HomeEvent) -> Unit): RowEventHandlers {
    val currentOnEvent by rememberUpdatedState(onEvent)
    return remember {
        RowEventHandlers(
            onLaunch = { app, source -> currentOnEvent(HomeEvent.AppLaunchRequested(app, source)) },
            onPreviewOpen = { app, key, source ->
                currentOnEvent(HomeEvent.NotificationPreviewTapped(app, key, source))
            },
            onPreviewDismiss = { key -> currentOnEvent(HomeEvent.NotificationPreviewDismissed(key)) },
            onOptions = { app -> currentOnEvent(HomeEvent.AppOptionsRequested(app)) },
            onFolder = { folderId -> currentOnEvent(HomeFolderEvent.Opened(folderId)) },
            onRowPopup = { app, source -> currentOnEvent(HomeEvent.RowPopupRequested(app, source)) },
            onDismissSuggestion = { app -> currentOnEvent(HomeEvent.SuggestionDismissed(app)) },
            onRemoveFavourite = { app -> currentOnEvent(HomeEvent.RemoveFavourite(app)) },
            onRemoveFavouriteShortcut = { shortcut ->
                currentOnEvent(HomeEvent.RemoveFavouriteShortcut(shortcut.key))
            },
            onShortcutLaunch = { shortcut, source ->
                currentOnEvent(HomeEvent.ShortcutRowLaunchRequested(shortcut, source))
            },
            onShortcutOptions = { shortcut, origin ->
                currentOnEvent(HomeEvent.ShortcutOptionsRequested(shortcut, origin))
            },
        )
    }
}

internal fun rowId(id: AppEntryId): String = "${id.packageName}/${id.activityName}/${id.profileSerial}"

internal fun entryIdOf(rowId: String): AppEntryId? {
    val parts = rowId.split('/')
    val serial = parts.getOrNull(2)?.toLongOrNull()
    return if (parts.size == ROW_ID_PARTS && serial != null) AppEntryId(parts[0], parts[1], serial) else null
}

private const val ROW_ID_PARTS = 3

internal fun Rect.toSourceBounds() = SourceBounds(
    left.roundToInt(),
    top.roundToInt(),
    right.roundToInt(),
    bottom.roundToInt(),
)
