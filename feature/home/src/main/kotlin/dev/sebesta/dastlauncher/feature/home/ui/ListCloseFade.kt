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
import kotlinx.coroutines.launch

/**
 * The column dipping out and back in while an open A–Z list closes, so the jump back to rest is never seen: it fades
 * to nothing, the list closes while nothing shows, and the favourites fade back in.
 */
@Stable
internal class ListCloseFade(private val scope: CoroutineScope) {
    /** The column's opacity, read in the layer phase. */
    val alpha = Animatable(1f)

    /** True while the list is fading out before it closes; the scrim fades with it. */
    var closing by mutableStateOf(false)
        private set

    private var job: Job? = null

    /** Fades out over [spec], runs [close] while nothing shows, then fades back in. A second call meanwhile waits. */
    fun start(spec: AnimationSpec<Float>, close: () -> Unit) {
        if (closing) return
        closing = true
        job = scope.launch {
            val animate = coroutineContext.motionDurationScale() > 0f
            if (animate) alpha.animateTo(0f, spec)
            // Not closing any more before [close] runs, so the close it triggers does not cancel this fade.
            closing = false
            close()
            if (animate) alpha.animateTo(1f, spec) else alpha.snapTo(1f)
        }
    }

    /** A touch or a jump while the list fades out keeps it: the fade stops and the column shows at once. */
    fun cancel() {
        if (!closing) return
        job?.cancel()
        job = null
        closing = false
        if (alpha.value != 1f) scope.launch { alpha.snapTo(1f) }
    }
}
