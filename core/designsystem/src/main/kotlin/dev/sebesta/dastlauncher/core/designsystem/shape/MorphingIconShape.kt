package dev.sebesta.dastlauncher.core.designsystem.shape

import android.graphics.Matrix
import androidx.compose.animation.core.Animatable
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.toPath
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

@Composable
fun rememberMorphingIconShape(target: AppIconShape): Shape {
    val reducedMotion = DastTheme.reducedMotion
    val spec = MaterialTheme.motionScheme.slowEffectsSpec<Float>()
    var from by remember { mutableStateOf(target) }
    var to by remember { mutableStateOf(target) }
    val progress = remember { Animatable(1f) }
    LaunchedEffect(target) {
        if (target == to) return@LaunchedEffect
        from = to
        to = target
        if (reducedMotion) {
            progress.snapTo(1f)
        } else {
            progress.snapTo(0f)
            progress.animateTo(1f, spec)
        }
    }
    val settled = progress.value == 1f && !progress.isRunning
    if (settled) return to.toShape()
    val morph = remember(from, to) { Morph(from.morphPolygon(), to.morphPolygon()) }
    return MorphShape(morph, progress.value)
}

private fun AppIconShape.morphPolygon(): RoundedPolygon =
    polygon() ?: checkNotNull(AppIconShape.Squircle.polygon())

private data class MorphShape(private val morph: Morph, private val progress: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = morph.toPath(progress)
        path.transform(Matrix().apply { setScale(size.width, size.height) })
        return Outline.Generic(path.asComposePath())
    }
}
