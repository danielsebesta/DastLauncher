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

@Stable
internal class ListCloseFade(private val scope: CoroutineScope) {
    val alpha = Animatable(1f)

    var closing by mutableStateOf(false)
        private set

    private var job: Job? = null

    fun start(spec: AnimationSpec<Float>, close: () -> Unit) {
        if (closing) return
        closing = true
        job = scope.launch {
            val animate = coroutineContext.motionDurationScale() > 0f
            if (animate) alpha.animateTo(0f, spec)
            closing = false
            close()
            if (animate) alpha.animateTo(1f, spec) else alpha.snapTo(1f)
        }
    }

    fun cancel() {
        if (!closing) return
        job?.cancel()
        job = null
        closing = false
        if (alpha.value != 1f) scope.launch { alpha.snapTo(1f) }
    }
}
