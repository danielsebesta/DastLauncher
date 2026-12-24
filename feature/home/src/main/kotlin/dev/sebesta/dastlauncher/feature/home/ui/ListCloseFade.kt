package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.sebesta.dastlauncher.core.designsystem.motion.motionDurationScale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

@Stable
internal class ListCloseFade(private val scope: CoroutineScope) {
    val alpha = Animatable(1f)

    val shift = Animatable(0f)

    var closing by mutableStateOf(false)
        private set

    val arrivalShift: Float get() = if (closing) 0f else shift.value

    private var job: Job? = null

    fun start(motion: ListCloseMotion, close: () -> Unit) {
        if (closing) return
        closing = true
        job = scope.launch {
            val animate = coroutineContext.motionDurationScale() > 0f
            if (animate) {
                val slideOut = launch { shift.animateTo(motion.distance, motion.spatial) }
                alpha.animateTo(HANDOFF_ALPHA, motion.effects)
                slideOut.cancel()
            }
            closing = false
            close()
            if (animate) {
                shift.snapTo(-motion.distance)
                coroutineScope {
                    launch { alpha.animateTo(1f, motion.effects) }
                    launch { shift.animateTo(0f, motion.spatial) }
                }
            } else {
                alpha.snapTo(1f)
                shift.snapTo(0f)
            }
        }
    }

    fun cancel() {
        if (!closing) return
        job?.cancel()
        job = null
        closing = false
        scope.launch {
            alpha.snapTo(1f)
            shift.snapTo(0f)
        }
    }
}

private const val HANDOFF_ALPHA = 0.2f

internal class ListCloseMotion(
    val effects: AnimationSpec<Float>,
    val spatial: AnimationSpec<Float>,
    val distance: Float,
)
