package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.util.lerp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import dev.sebesta.dastlauncher.core.designsystem.motion.motionDurationScale
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch

/**
 * Home settling into place each time it comes back on screen after being away, from an app or the lock screen: it
 * grows from slightly smaller and fades in over the wallpaper, on the standard spatial spring. With reduced motion,
 * or the system's animation scale at 0, home is simply there.
 *
 * The value is the arrival's progress, 0 as home starts and 1 once it has settled.
 */
@Composable
internal fun rememberHomeArrival(reducedMotion: Boolean): Animatable<Float, AnimationVector1D> {
    val arrival = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val spec by rememberUpdatedState(MaterialTheme.motionScheme.defaultSpatialSpec<Float>())
    val reduced by rememberUpdatedState(reducedMotion)
    // The first start is home being created (or recreated after a rotation): it is drawn settled, only a return to
    // home after it has been away arrives.
    val starts = remember { intArrayOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        if (starts[0]++ == 0 || reduced) return@LifecycleEventEffect
        // Undispatched, so the first frame after the start already draws the arrival's start, never a settled home.
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            arrival.snapTo(0f)
            if (coroutineContext.motionDurationScale() <= 0f) {
                arrival.snapTo(1f)
            } else {
                arrival.animateTo(1f, spec)
            }
        }
    }
    return arrival
}

/** Draws home at the [arrival]'s progress; read in the layer phase, so the arrival never recomposes home. */
internal fun Modifier.homeArrival(arrival: Animatable<Float, AnimationVector1D>): Modifier = graphicsLayer {
    val progress = arrival.value
    if (progress >= 1f) return@graphicsLayer
    alpha = lerp(HomeTokens.ARRIVAL_ALPHA_FROM, 1f, progress.coerceIn(0f, 1f))
    val scale = lerp(HomeTokens.ARRIVAL_SCALE_FROM, 1f, progress)
    scaleX = scale
    scaleY = scale
    // Home grows toward the thumb zone at the bottom, where the hand that just left the app is.
    transformOrigin = TransformOrigin(pivotFractionX = 0.5f, pivotFractionY = ARRIVAL_PIVOT_Y)
}

private const val ARRIVAL_PIVOT_Y = 0.8f
