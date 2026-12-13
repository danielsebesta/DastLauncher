package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Rect
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.feature.home.data.RowNotifications
import kotlin.math.roundToInt

/**
 * What every row of the column needs from the screen around it.
 *
 * @property showFavouriteLabels favourite rows draw their name; their icon is always drawn (settings spec rule 37).
 * @property drag the favourites drag preview; idle at rest, so rows draw exactly as they always have.
 * @property reducedMotion true when placement changes must be immediate rather than animated.
 * @property onReorderFavourite a favourite row asked to move from one block position to another, by the
 *   "Move up" and "Move down" actions: the non-gesture route to the same write-through a drag commits.
 */
@Immutable
internal class RowEnvironment(
    val thumbSide: ThumbSide,
    val bounds: RowBoundsRegistry,
    val swipe: RowSwipeState,
    val highlighted: RowRef?,
    val notifications: RowNotifications,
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
)

internal fun rowId(id: AppEntryId): String = "${id.packageName}/${id.activityName}/${id.profileSerial}"

internal fun Rect.toSourceBounds() = SourceBounds(
    left.roundToInt(),
    top.roundToInt(),
    right.roundToInt(),
    bottom.roundToInt(),
)
