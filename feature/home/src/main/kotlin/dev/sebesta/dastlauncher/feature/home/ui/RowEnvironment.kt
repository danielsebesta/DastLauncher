package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Rect
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.feature.home.data.SourceBounds
import dev.sebesta.dastlauncher.feature.home.data.ThumbSide
import kotlin.math.roundToInt

/** What every row of both layers needs from the screen around it. */
@Immutable
internal class RowEnvironment(
    val thumbSide: ThumbSide,
    val bounds: RowBoundsRegistry,
    val swipe: RowSwipeState,
    val highlightedId: String?,
    val onLaunch: (AppEntry, SourceBounds?) -> Unit,
    val onOptions: (AppEntry) -> Unit,
)

internal fun rowId(id: AppEntryId): String = "${id.packageName}/${id.activityName}/${id.profileSerial}"

internal fun Rect.toSourceBounds() =
    SourceBounds(left.roundToInt(), top.roundToInt(), right.roundToInt(), bottom.roundToInt())
