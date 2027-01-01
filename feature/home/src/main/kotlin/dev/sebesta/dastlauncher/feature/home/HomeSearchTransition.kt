package dev.sebesta.dastlauncher.feature.home

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateTo
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.sebesta.dastlauncher.core.designsystem.motion.HomeMotionDefaults
import dev.sebesta.dastlauncher.core.designsystem.motion.motionDurationScale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Stable
class HomeSearchTransition(private val scope: CoroutineScope) {
    val progress = mutableFloatStateOf(0f)

    var mounted by mutableStateOf(false)
        private set

    var keyboardEnabled by mutableStateOf(false)
        private set

    var dragging by mutableStateOf(false)
        private set

    var committed by mutableStateOf(false)
        private set

    private var job: Job? = null

    private var settling = AnimationState(initialValue = 0f)

    private var dragCommit = false

    fun shownProgress(): Float = progress.floatValue.coerceIn(0f, 1f)

    fun beginDrag() {
        job?.cancel()
        job = null
        mounted = true
        dragging = true
        committed = false
        dragCommit = false
        keyboardEnabled = false
        progress.floatValue = 0f
    }

    fun dragTo(value: Float) {
        if (!dragging) return
        progress.floatValue = value.coerceIn(0f, 1f)
    }

    fun release(
        commit: Boolean,
        reducedMotion: Boolean,
        velocity: Float = 0f,
        spec: FiniteAnimationSpec<Float> = HomeMotionDefaults.searchSettleSpec(),
    ) {
        if (!dragging) return
        dragging = false
        committed = commit
        dragCommit = commit
        keyboardEnabled = commit
        animateTo(target = if (commit) 1f else 0f, reducedMotion = reducedMotion, velocity = velocity, spec = spec) {
            if (!commit) mounted = false
        }
    }

    fun open(
        reducedMotion: Boolean,
        spec: FiniteAnimationSpec<Float> = HomeMotionDefaults.searchSettleSpec(),
    ) {
        mounted = true
        dragging = false
        committed = true
        dragCommit = false
        keyboardEnabled = true
        animateTo(target = 1f, reducedMotion = reducedMotion, velocity = currentVelocity(), spec = spec)
    }

    fun close(
        reducedMotion: Boolean,
        spec: FiniteAnimationSpec<Float> = HomeMotionDefaults.searchSettleSpec(),
    ) {
        dragging = false
        dragCommit = false
        keyboardEnabled = false
        animateTo(target = 0f, reducedMotion = reducedMotion, velocity = currentVelocity(), spec = spec) {
            mounted = false
            committed = false
        }
    }

    fun closeImmediately() {
        job?.cancel()
        job = null
        dragging = false
        committed = false
        dragCommit = false
        keyboardEnabled = false
        mounted = false
        progress.floatValue = 0f
    }

    fun consumeDragCommit(): Boolean {
        val value = dragCommit
        dragCommit = false
        return value
    }

    private fun currentVelocity(): Float = if (job?.isActive == true) settling.velocity else 0f

    private fun animateTo(
        target: Float,
        reducedMotion: Boolean,
        velocity: Float,
        spec: FiniteAnimationSpec<Float>,
        onFinished: () -> Unit = {},
    ) {
        job?.cancel()
        job = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            if (!reducedMotion && coroutineContext.motionDurationScale() > 0f) settle(target, velocity, spec)
            progress.floatValue = target
            onFinished()
        }
    }

    private suspend fun settle(target: Float, velocity: Float, spec: FiniteAnimationSpec<Float>) {
        settling = AnimationState(progress.floatValue, velocity)
        settling.animateTo(target, spec) {
            progress.floatValue = value
            val arrived = if (target > 0f) value >= target else value <= target
            if (arrived) cancelAnimation()
        }
    }
}
