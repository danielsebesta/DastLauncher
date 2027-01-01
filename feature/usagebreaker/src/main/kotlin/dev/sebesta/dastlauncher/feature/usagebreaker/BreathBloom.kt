package dev.sebesta.dastlauncher.feature.usagebreaker

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.util.lerp
import dev.sebesta.dastlauncher.core.designsystem.motion.expressiveSpatialSpec
import dev.sebesta.dastlauncher.core.designsystem.shape.BloomPetals
import dev.sebesta.dastlauncher.core.designsystem.shape.BloomShape

@Composable
internal fun BreathBloom(motion: BreathMotion, finished: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val glow = colors.primary
    val layers = remember(colors) {
        listOf(
            BloomLayer(
                petals = BloomPetals.Burst,
                heart = colors.primary.copy(alpha = 0.5f),
                edge = colors.primary.copy(alpha = 0.12f),
                closedSize = 0.34f,
                openSize = 1f,
                turnDegrees = 60f,
            ),
            BloomLayer(
                petals = BloomPetals.Flower,
                heart = colors.primary.copy(alpha = 0.7f),
                edge = colors.primary.copy(alpha = 0.22f),
                closedSize = 0.28f,
                openSize = 0.78f,
                turnDegrees = -80f,
            ),
            BloomLayer(
                petals = BloomPetals.Cookie,
                heart = lerp(colors.primary, colors.onPrimaryContainer, 0.35f),
                edge = colors.primary,
                closedSize = 0.2f,
                openSize = 0.46f,
                turnDegrees = 100f,
            ),
        )
    }
    val reward by animateFloatAsState(
        targetValue = if (finished) FINISHED_OPENNESS else 0f,
        animationSpec = expressiveSpatialSpec(),
        label = "finished bloom",
    )
    Canvas(modifier) {
        val heart = maxOf(motion.openness(0), reward)
        drawCircle(
            Brush.radialGradient(listOf(glow.copy(alpha = GLOW_ALPHA * heart), Color.Transparent)),
        )
        layers.forEachIndexed { index, layer ->
            val openness = maxOf(motion.openness(layers.lastIndex - index), reward)
            drawLayer(layer, openness, layer.turnDegrees * (motion.turn() + openness))
        }
    }
}

private class BloomLayer(
    petals: BloomPetals,
    val heart: Color,
    val edge: Color,
    val closedSize: Float,
    val openSize: Float,
    val turnDegrees: Float,
) {
    val shape = BloomShape(petals)
}

private fun DrawScope.drawLayer(layer: BloomLayer, openness: Float, degrees: Float) {
    val side = size.minDimension * lerp(layer.closedSize, layer.openSize, openness)
    withTransform(
        {
            rotate(degrees)
            translate(center.x - side / 2, center.y - side / 2)
            scale(side, side, pivot = Offset.Zero)
        },
    ) {
        drawPath(
            path = layer.shape.unitPath(openness),
            brush = Brush.radialGradient(
                colors = listOf(layer.heart, layer.edge),
                center = Offset(UNIT_MIDDLE, UNIT_MIDDLE),
                radius = EDGE_RADIUS,
            ),
        )
    }
}

private const val FINISHED_OPENNESS = 0.55f
private const val GLOW_ALPHA = 0.28f
private const val UNIT_MIDDLE = 0.5f
private const val EDGE_RADIUS = 0.62f
