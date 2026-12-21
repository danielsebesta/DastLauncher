package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

internal object GradientLightWavePainter : MediaLightWavePainter {
    override fun draw(scope: DrawScope, origin: Offset, progress: Float, color: Color) {
        val radius = LightWaveGeometry.radius(origin, scope.size, progress)
        if (radius <= 0f) return
        val edge = color.copy(alpha = LightWaveGeometry.alpha(progress))
        val brush = Brush.radialGradient(
            0f to Color.Transparent,
            (1f - LightWaveGeometry.BAND_FRACTION) to edge.copy(alpha = edge.alpha * INNER_GLOW),
            1f to edge,
            center = origin,
            radius = radius,
        )
        scope.drawCircle(brush = brush, radius = radius, center = origin)
    }

    private const val INNER_GLOW = 0.35f
}
