package dev.sebesta.dastlauncher.core.ui.back

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import dev.sebesta.dastlauncher.core.designsystem.motion.motionDurationScale
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * How far a predictive back gesture has gone over a surface that previews it, from 0 (not started) to 1.
 *
 * Read [progress] while drawing, in a `graphicsLayer` block, so the gesture's frames redraw the surface without
 * recomposing it. A cancelled gesture settles back to 0 on the theme's effects spec instead of jumping (at once when
 * the system's animator scale is 0), and a new gesture takes over from wherever that settle is. A committed gesture
 * keeps its progress, so the surface's exit continues from the frame the finger left it on; [reset] clears it once
 * the surface is gone.
 */
@Stable
class BackPreview internal constructor(
    private val scope: CoroutineScope,
    private val settleSpec: () -> FiniteAnimationSpec<Float>,
) {
    private val animatable = Animatable(0f)

    val progress: Float
        get() = animatable.value

    internal suspend fun follow(progress: Float) {
        animatable.snapTo(progress.coerceIn(0f, 1f))
    }

    // The gesture's own coroutine is cancelled by the time this runs, so the settle needs a scope of its own.
    internal fun settle() {
        scope.launch {
            if (coroutineContext.motionDurationScale() <= 0f) {
                animatable.snapTo(0f)
            } else {
                animatable.animateTo(0f, settleSpec())
            }
        }
    }

    /** Back to 0 at once, for a surface that stays on screen after the gesture committed, such as a settings root. */
    fun reset() {
        scope.launch { animatable.snapTo(0f) }
    }
}

@Composable
fun rememberBackPreview(): BackPreview {
    val scope = rememberCoroutineScope()
    val settleSpec by rememberUpdatedState(MaterialTheme.motionScheme.fastEffectsSpec<Float>())
    return remember(scope) { BackPreview(scope) { settleSpec } }
}

/**
 * A predictive back handler that drives [preview] and runs [onBack] when the gesture commits. With reduced motion,
 * or on a system that delivers only the completed back, there is no preview and the commit runs at once.
 */
@Composable
fun BackPreviewHandler(preview: BackPreview, enabled: Boolean = true, onBack: () -> Unit) {
    val reducedMotion = DastTheme.reducedMotion
    val currentOnBack by rememberUpdatedState(onBack)
    PredictiveBackHandler(enabled = enabled) { events ->
        try {
            events.collect { event -> if (!reducedMotion) preview.follow(event.progress) }
        } catch (cancelled: CancellationException) {
            preview.settle()
            throw cancelled
        }
        currentOnBack()
    }
}
