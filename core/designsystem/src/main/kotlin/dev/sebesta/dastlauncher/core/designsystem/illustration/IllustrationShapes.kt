package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun IllustrationScope.scallop(
    centre: Offset,
    radius: Float,
    wave: Float,
    lobes: Int,
    color: Color,
) = fill(color) {
    val steps = lobes * STEPS_PER_LOBE
    repeat(steps) { step ->
        val angle = 2 * PI * step / steps
        val reach = radius + wave * cos(lobes * angle).toFloat()
        val x = centre.x + reach * cos(angle).toFloat()
        val y = centre.y + reach * sin(angle).toFloat()
        if (step == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private const val STEPS_PER_LOBE = 24
