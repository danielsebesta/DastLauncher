package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.rail.GestureExclusionPlanner
import dev.sebesta.dastlauncher.feature.home.rail.PxRect

internal fun plannedExclusionRect(
    coordinates: LayoutCoordinates,
    thumbSide: ThumbSide,
    systemGestureLeftPx: Int,
    systemGestureRightPx: Int,
): Rect {
    val whole = PxRect(0f, 0f, coordinates.size.width.toFloat(), coordinates.size.height.toFloat())
    val planned = GestureExclusionPlanner.plan(
        strip = whole,
        thumbSide = thumbSide,
        systemGestureLeftPx = systemGestureLeftPx.toFloat(),
        systemGestureRightPx = systemGestureRightPx.toFloat(),
    ).firstOrNull()
    return planned?.let { Rect(it.left, it.top, it.right, it.bottom) } ?: Rect.Zero
}
