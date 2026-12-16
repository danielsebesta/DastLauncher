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

/**
 * The icon shape [target] reached by morphing from the shape shown before it: the outline flows from one shape into
 * the next (a circle grows its petals into a cookie) instead of swapping. Meant for the icon shape picker's preview,
 * one of the expressive moments. With reduced motion the shape changes at once.
 *
 * The device's own mask has no outline to morph, so on the way in and out it stands in as a squircle and is swapped
 * for the real mask once the morph has settled.
 */
@Composable
fun rememberMorphingIconShape(target: AppIconShape): Shape {
    val reducedMotion = DastTheme.reducedMotion
    // An effects spring never overshoots, so the outline flows into place without extrapolated in-between shapes.
    val spec = MaterialTheme.motionScheme.slowEffectsSpec<Float>()
    var from by remember { mutableStateOf(target) }
    var to by remember { mutableStateOf(target) }
    val progress = remember { Animatable(1f) }
    LaunchedEffect(target) {
        if (target == to) return@LaunchedEffect
        // A change mid-morph starts from where the outline is heading, which is close enough to where it is.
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

/** A [Morph] at [progress], drawn over the unit square it was built in; a new progress is a new shape. */
private data class MorphShape(private val morph: Morph, private val progress: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = morph.toPath(progress)
        path.transform(Matrix().apply { setScale(size.width, size.height) })
        return Outline.Generic(path.asComposePath())
    }
}
