package dev.sebesta.dastlauncher.feature.home.returning

import androidx.compose.animation.core.spring
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.util.lerp

internal class IconFlight(private val icon: Rect, private val screen: Size) {
    private val windowCenter = Offset(screen.width * WINDOW_CENTER_X, screen.height * WINDOW_CENTER_Y)

    fun boundsAt(progress: Float): Rect {
        val away = (1f - progress).coerceIn(0f, 1f)
        val width = lerp(icon.width, screen.minDimension * WINDOW_WIDTH, away)
        val size = Size(width, width * icon.height / icon.width)
        val center = icon.size.center + (windowCenter - icon.center) * (AHEAD_OF_CARRIER * away)
        return Rect(center - size.center, size)
    }

    companion object {
        val Spec = spring<Float>(dampingRatio = 0.75f, stiffness = 200f)

        private const val WINDOW_WIDTH = 0.3f
        private const val WINDOW_CENTER_X = 0.5f
        private const val WINDOW_CENTER_Y = 0.57f
        private const val AHEAD_OF_CARRIER = 0.53f
    }
}
