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

    internal fun settle() {
        scope.launch {
            if (coroutineContext.motionDurationScale() <= 0f) {
                animatable.snapTo(0f)
            } else {
                animatable.animateTo(0f, settleSpec())
            }
        }
    }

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
