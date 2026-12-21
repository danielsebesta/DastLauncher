package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.math.hypot
import kotlin.math.max

internal object LightWaveGeometry {
    const val PEAK_ALPHA = 0.22f
    const val BAND_FRACTION = 0.35f

    fun reach(origin: Offset, size: Size): Float = max(
        max(hypot(origin.x, origin.y), hypot(size.width - origin.x, origin.y)),
        max(hypot(origin.x, size.height - origin.y), hypot(size.width - origin.x, size.height - origin.y)),
    )

    fun radius(origin: Offset, size: Size, progress: Float): Float = reach(origin, size) * progress

    fun alpha(progress: Float): Float = PEAK_ALPHA * (1f - progress)
}
