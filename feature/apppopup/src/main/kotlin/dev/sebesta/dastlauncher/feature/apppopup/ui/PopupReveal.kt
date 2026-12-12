package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * How far the popup has grown out of its row, from 0 (the row) to 1 (the card). With reduced motion the card does not
 * grow: [growth] stays 1 and the card fades in at its place instead.
 */
@Stable
internal class PopupReveal(
    private val reducedMotion: Boolean,
    private val growSpec: FiniteAnimationSpec<Float>,
    private val fadeSpec: FiniteAnimationSpec<Float>,
    private val scope: CoroutineScope,
    private val onClose: () -> Unit,
) {
    private val shown = Animatable(if (reducedMotion) 1f else 0f)
    private var closing by mutableStateOf(false)

    val isClosing: Boolean
        get() = closing

    val progress: Float
        get() = shown.value

    val growth: Float
        get() = if (reducedMotion) 1f else shown.value

    val opacity: Float
        get() = if (reducedMotion) shown.value.coerceIn(0f, 1f) else 1f

    suspend fun open() {
        if (!reducedMotion) shown.animateTo(1f, growSpec)
    }

    /** Shrinks the card back into its row, then reports [onClose]. Asking again while it shrinks does nothing. */
    fun close() {
        if (closing) return
        closing = true
        scope.launch {
            shown.animateTo(0f, if (reducedMotion) fadeSpec else growSpec)
            onClose()
        }
    }

    suspend fun follow(backProgress: Float) {
        if (!reducedMotion) shown.snapTo(1f - backProgress * PopupMetrics.ROW_POPUP_BACK_SHRINK)
    }

    suspend fun restore() {
        shown.animateTo(1f, growSpec)
    }
}

@Composable
internal fun rememberPopupReveal(onClose: () -> Unit): PopupReveal {
    val reducedMotion = DastTheme.reducedMotion
    val scope = rememberCoroutineScope()
    val growSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val fadeSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val currentOnClosed by rememberUpdatedState(onClose)
    val reveal = remember { PopupReveal(reducedMotion, growSpec, fadeSpec, scope) { currentOnClosed() } }
    LaunchedEffect(reveal) { reveal.open() }
    // Predictive back shrinks the card into its row while the gesture runs, and grows it back if it is cancelled.
    PredictiveBackHandler(enabled = !reveal.isClosing) { backEvents ->
        try {
            backEvents.collect { reveal.follow(it.progress) }
            reveal.close()
        } catch (cancelled: CancellationException) {
            reveal.restore()
            throw cancelled
        }
    }
    return reveal
}
