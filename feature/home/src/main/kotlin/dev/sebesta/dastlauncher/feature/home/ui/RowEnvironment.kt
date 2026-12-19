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

/**
 * What every row of the column needs from the screen around it.
 *
 * @property highlighted the rail-chosen row as state, read per row through `derivedStateOf`: the surface
 *   never reads its value, so a scrub step recomposes only the rows whose highlight actually flips.
 * @property notifications each row's notifications as state, for the same reason: one app's new
 *   notification recomposes that app's rows, not the whole column.
 * @property showFavouriteLabels favourite rows draw their name; their icon is always drawn (settings spec rule 37).
 * @property drag the favourites drag preview; idle at rest, so rows draw exactly as they always have.
 * @property reducedMotion true when placement changes must be immediate rather than animated.
 * @property onReorderFavourite a favourite row asked to move from one block position to another, by the
 *   "Move up" and "Move down" actions: the non-gesture route to the same write-through a drag commits.
 * @property onDismissSuggestion dismisses one suggested row; only suggestion rows call it (parity H5).
 */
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
    val drag: FavouriteDragState = FavouriteDragState(),
    val reducedMotion: Boolean = false,
    val onReorderFavourite: (Int, Int) -> Unit = { _, _ -> },
    val onDismissSuggestion: (AppEntry) -> Unit = {},
    /** A shortcut row was tapped, with its bounds for the start animation. */
    val onShortcutLaunch: (HomeShortcut, SourceBounds?) -> Unit = { _, _ -> },
    /** A shortcut row asked for its sheet (long-press, swipe, keyboard or TalkBack action). */
    val onShortcutOptions: (HomeShortcut, ShortcutSheetOriginState) -> Unit = { _, _ -> },
    /**
     * Loads a shortcut's icon bitmap at [sizePx], or null for the letter plate. Supplied by the route from
     * the resolver; rows never ask the system themselves.
     */
    val loadShortcutIcon: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)? = null,
    /**
     * Changes when a shortcut icon must be asked for again in another style: the themed switch or
     * the derived-glyph setting flipped. A row keys its icon load on it, as an app row re-asks.
     */
    val shortcutIconRevision: Int = 0,
)

/**
 * Whether row [id] is in use in a way its own click does not see: chosen by the rail, held or dragged as a
 * favourite, or swiped. The row then wears the same plate a press gives it. Reads snapshot state, so call
 * it inside a per-row `derivedStateOf`: every row subscribes, but only a row whose answer flips recomposes.
 */
internal fun RowEnvironment.rowInUse(layer: RowLayer, id: String): Boolean =
    highlighted.value == RowRef(layer, id) || drag.isHeld(id) || swipe.isSwiped(id)

@Immutable
private data class RowEventHandlers(
    val onLaunch: (AppEntry, SourceBounds?) -> Unit,
    val onPreviewOpen: (AppEntry, String, SourceBounds?) -> Unit,
    val onPreviewDismiss: (String) -> Unit,
    val onOptions: (AppEntry) -> Unit,
    val onFolder: (Long) -> Unit,
    val onRowPopup: (AppEntry, SourceBounds) -> Unit,
    val onReorderFavourite: (Int, Int) -> Unit,
    val onDismissSuggestion: (AppEntry) -> Unit,
    val onShortcutLaunch: (HomeShortcut, SourceBounds?) -> Unit,
    val onShortcutOptions: (HomeShortcut, ShortcutSheetOriginState) -> Unit,
)

/** Everything a row needs from the screen around it, wired to home events. */
@Composable
internal fun rowEnvironment(scene: HomeScene, onEvent: (HomeEvent) -> Unit): RowEnvironment {
    val gestures = scene.gestures
    val handlers = rememberRowEventHandlers(onEvent)
    val thumbSide = scene.state.preferences.thumbSide
    val showFavouriteLabels = scene.state.preferences.showFavouriteLabels
    val shortcutIconRevision = listOf(
        scene.state.preferences.themedIcons,
        scene.state.preferences.deriveGlyph,
    ).hashCode()
    // Wrapped once per map and handed over as state: the environment itself stays the same instance when
    // only notifications change, so rows keep their remembered lambdas and actions.
    val wrappedNotifications = remember(scene.state.notifications) { RowNotifications(scene.state.notifications) }
    val notifications = rememberUpdatedState(wrappedNotifications)
    return remember(
        thumbSide,
        gestures.bounds,
        gestures.swipe,
        gestures.highlightedState,
        notifications,
        showFavouriteLabels,
        gestures.drag,
        scene.column.reducedMotion,
        handlers,
        scene.loadShortcutRowIcon,
        shortcutIconRevision,
    ) {
        RowEnvironment(
            thumbSide = thumbSide,
            bounds = gestures.bounds,
            swipe = gestures.swipe,
            // The state itself, never its value: reading it here would recompose the whole surface
            // on every scrub step and hand every row a new environment.
            highlighted = gestures.highlightedState,
            notifications = notifications,
            onLaunch = handlers.onLaunch,
            onPreviewOpen = handlers.onPreviewOpen,
            onPreviewDismiss = handlers.onPreviewDismiss,
            onOptions = handlers.onOptions,
            onFolder = handlers.onFolder,
            onRowPopup = handlers.onRowPopup,
            showFavouriteLabels = showFavouriteLabels,
            drag = gestures.drag,
            reducedMotion = scene.column.reducedMotion,
            onReorderFavourite = handlers.onReorderFavourite,
            onDismissSuggestion = handlers.onDismissSuggestion,
            onShortcutLaunch = handlers.onShortcutLaunch,
            onShortcutOptions = handlers.onShortcutOptions,
            loadShortcutIcon = scene.loadShortcutRowIcon,
            shortcutIconRevision = shortcutIconRevision,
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
            onReorderFavourite = { from, to -> currentOnEvent(HomeEvent.Reorder(from, to)) },
            onDismissSuggestion = { app -> currentOnEvent(HomeEvent.SuggestionDismissed(app)) },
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

/** The entry a [rowId] names, or null when [rowId] is not one. Package and activity names never hold a slash. */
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
