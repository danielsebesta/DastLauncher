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
)

internal fun rowId(id: AppEntryId): String = "${id.packageName}/${id.activityName}/${id.profileSerial}"

internal fun Rect.toSourceBounds() = SourceBounds(
    left.roundToInt(),
    top.roundToInt(),
    right.roundToInt(),
    bottom.roundToInt(),
)
