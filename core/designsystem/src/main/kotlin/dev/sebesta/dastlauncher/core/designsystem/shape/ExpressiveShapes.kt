@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package dev.sebesta.dastlauncher.core.designsystem.shape

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.rectangle

private const val SQUIRCLE_RADIUS = 0.8f
private const val SQUIRCLE_SMOOTHING = 1f
private const val ROUNDED_SQUARE_RADIUS = 0.5f
private const val SQUARE_RADIUS = 0.1f
private const val TEARDROP_ROUND_RADIUS = 1f
private const val TEARDROP_POINT_RADIUS = 0.1f

private val PEBBLE_VERTICES = floatArrayOf(0.95f, 0.1f, 0.35f, 0.95f, -0.6f, 0.75f, -0.95f, -0.15f, -0.1f, -0.9f)
private const val PEBBLE_RADIUS = 0.45f
private const val PEBBLE_SMOOTHING = 0.6f

internal fun AppIconShape.polygon(): RoundedPolygon? = when (this) {
    AppIconShape.System -> null

    AppIconShape.Circle -> MaterialShapes.Circle

    AppIconShape.Squircle -> square(CornerRounding(SQUIRCLE_RADIUS, SQUIRCLE_SMOOTHING))

    AppIconShape.RoundedSquare -> square(CornerRounding(ROUNDED_SQUARE_RADIUS))

    AppIconShape.Square -> square(CornerRounding(SQUARE_RADIUS))

    AppIconShape.Teardrop -> teardrop()

    AppIconShape.Cookie4 -> MaterialShapes.Cookie4Sided

    AppIconShape.Cookie7 -> MaterialShapes.Cookie7Sided

    AppIconShape.Clover4 -> MaterialShapes.Clover4Leaf

    AppIconShape.Arch -> MaterialShapes.Arch

    AppIconShape.SoftBurst -> MaterialShapes.SoftBurst

    AppIconShape.Pebble -> RoundedPolygon(
        vertices = PEBBLE_VERTICES,
        rounding = CornerRounding(PEBBLE_RADIUS, PEBBLE_SMOOTHING),
    ).normalized()
}

private fun square(
    rounding: CornerRounding,
): RoundedPolygon = RoundedPolygon.rectangle(rounding = rounding).normalized()

private fun teardrop(): RoundedPolygon {
    val round = CornerRounding(TEARDROP_ROUND_RADIUS)
    return RoundedPolygon.rectangle(
        perVertexRounding = listOf(round, CornerRounding(TEARDROP_POINT_RADIUS), round, round),
    ).normalized()
}

@Composable
fun AppIconShape.toShape(): Shape {
    val polygon = remember(this) { polygon() } ?: return rememberSystemIconShape()
    return polygon.toShape()
}

@Composable
private fun rememberSystemIconShape(): Shape {
    val configuration = LocalConfiguration.current
    return remember(configuration) { SystemIconShapeCache.Shared.shapeFor(configuration) }
}

@Composable
fun chosenIconShapeOrNull(): Shape? {
    val chosen = LocalAppIconShape.current
    return if (chosen == AppIconShape.System) null else chosen.toShape()
}

@Composable
fun letterBubbleShape(): Shape = LocalAppIconShape.current.toShape()

fun roundedCornerShape(corner: Dp): Shape = RoundedCornerShape(corner)
