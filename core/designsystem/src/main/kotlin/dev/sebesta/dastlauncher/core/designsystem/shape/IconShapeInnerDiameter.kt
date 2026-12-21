package dev.sebesta.dastlauncher.core.designsystem.shape

import androidx.graphics.shapes.Cubic
import androidx.graphics.shapes.RoundedPolygon
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.hypot
import kotlin.math.min

fun AppIconShape.innerDiameterFraction(): Float = innerDiameters.getOrPut(this) { innerDiameterOf(polygon()) }

private val innerDiameters = ConcurrentHashMap<AppIconShape, Float>()

internal fun innerDiameterOf(polygon: RoundedPolygon?): Float {
    if (polygon == null) return 1f
    var nearest = Float.MAX_VALUE
    polygon.cubics.forEach { cubic ->
        for (step in 0..SAMPLES_PER_CUBIC) {
            nearest = min(nearest, distanceFromCentre(cubic, step.toFloat() / SAMPLES_PER_CUBIC))
        }
    }
    return (2f * nearest).coerceIn(0f, 1f)
}

private fun distanceFromCentre(cubic: Cubic, t: Float): Float {
    val u = 1f - t
    val a = u * u * u
    val b = 3f * u * u * t
    val c = 3f * u * t * t
    val d = t * t * t
    val x = a * cubic.anchor0X + b * cubic.control0X + c * cubic.control1X + d * cubic.anchor1X
    val y = a * cubic.anchor0Y + b * cubic.control0Y + c * cubic.control1Y + d * cubic.anchor1Y
    return hypot(x - CENTRE, y - CENTRE)
}

private const val SAMPLES_PER_CUBIC = 24
private const val CENTRE = 0.5f
