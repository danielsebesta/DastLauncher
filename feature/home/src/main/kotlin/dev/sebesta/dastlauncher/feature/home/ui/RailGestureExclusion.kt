package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.feature.home.data.ThumbSide
import dev.sebesta.dastlauncher.feature.home.rail.GestureExclusionPlanner
import dev.sebesta.dastlauncher.feature.home.rail.PxRect

/** The rail's exclusion band in local coordinates, or an empty rect when the planner asks for no exclusion. */
internal fun plannedExclusionRect(
    coordinates: LayoutCoordinates,
    density: Density,
    thumbSide: ThumbSide,
    systemGestureLeftPx: Int,
    systemGestureRightPx: Int,
): Rect {
    val whole = PxRect(0f, 0f, coordinates.size.width.toFloat(), coordinates.size.height.toFloat())
    val planned = GestureExclusionPlanner.plan(
        strip = whole,
        density = density.density,
        thumbSide = thumbSide,
        systemGestureLeftPx = systemGestureLeftPx.toFloat(),
        systemGestureRightPx = systemGestureRightPx.toFloat(),
    ).firstOrNull()
    return planned?.let { Rect(it.left, it.top, it.right, it.bottom) } ?: Rect.Zero
}
