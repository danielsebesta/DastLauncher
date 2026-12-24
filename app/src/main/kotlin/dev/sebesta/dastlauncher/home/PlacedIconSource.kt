package dev.sebesta.dastlauncher.home

import androidx.compose.ui.geometry.Rect
import dev.sebesta.dastlauncher.core.ui.launch.LaunchIcons
import dev.sebesta.dastlauncher.data.apps.LaunchIconSource
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import kotlin.math.roundToInt

internal class PlacedIconSource(
    private val icons: LaunchIcons,
    private val touchGuard: LaunchTouchGuard,
) : LaunchIconSource {
    override fun boundsOf(target: Any?, near: SourceBounds?): SourceBounds? =
        icons.boundsOf(target, near?.toRect())?.toSourceBounds()

    override fun onLaunched(target: Any?) {
        touchGuard.onLaunched()
        icons.onLaunched(target)
    }

    private fun SourceBounds.toRect() =
        Rect(left.toFloat(), top.toFloat(), right.toFloat(), bottom.toFloat())

    private fun Rect.toSourceBounds() =
        SourceBounds(left.roundToInt(), top.roundToInt(), right.roundToInt(), bottom.roundToInt())
}
