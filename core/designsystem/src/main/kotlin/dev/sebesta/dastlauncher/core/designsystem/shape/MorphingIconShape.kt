package dev.sebesta.dastlauncher.core.designsystem.shape

import android.graphics.Matrix
import androidx.compose.animation.core.Animatable
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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
    val settled = rememberUpdatedState(to.toShape())
    return remember {
        val morph = derivedStateOf { Morph(from.morphPolygon(), to.morphPolygon()) }
        MorphingIconShape(morph, progress.asState(), settled)
    }
}

private fun AppIconShape.morphPolygon(): RoundedPolygon =
    polygon() ?: checkNotNull(AppIconShape.Squircle.polygon())

private class MorphingIconShape(
    private val morph: State<Morph>,
    private val progress: State<Float>,
    private val settled: State<Shape>,
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        if (progress.value == 1f) return settled.value.createOutline(size, layoutDirection, density)
        val path = morph.value.toPath(progress.value)
        path.transform(Matrix().apply { setScale(size.width, size.height) })
        return Outline.Generic(path.asComposePath())
    }
}
