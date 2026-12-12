package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Rect
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.feature.home.data.RowNotifications
import dev.sebesta.dastlauncher.feature.home.data.ThumbSide
import kotlin.math.roundToInt

/** What every row of the column needs from the screen around it. */
@Immutable
internal class RowEnvironment(
    val thumbSide: ThumbSide,
    val bounds: RowBoundsRegistry,
    val swipe: RowSwipeState,
    val highlighted: RowRef?,
    val notifications: RowNotifications,
    val onLaunch: (AppEntry, SourceBounds?) -> Unit,
    val onOptions: (AppEntry) -> Unit,
    val onFolder: (Long) -> Unit,
    val onRowPopup: (AppEntry, SourceBounds) -> Unit,
)

internal fun rowId(id: AppEntryId): String = "${id.packageName}/${id.activityName}/${id.profileSerial}"

internal fun Rect.toSourceBounds() =
    SourceBounds(left.roundToInt(), top.roundToInt(), right.roundToInt(), bottom.roundToInt())
