package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Rect
import dev.sebesta.dastlauncher.feature.home.data.AppKey
import dev.sebesta.dastlauncher.feature.home.data.HomeApp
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
    val onLaunch: (HomeApp, SourceBounds?) -> Unit,
    val onOptions: (HomeApp) -> Unit,
)

internal fun rowId(key: AppKey): String = "${key.packageName}/${key.activityName}/${key.profileSerial}"

internal fun Rect.toSourceBounds() =
    SourceBounds(left.roundToInt(), top.roundToInt(), right.roundToInt(), bottom.roundToInt())
