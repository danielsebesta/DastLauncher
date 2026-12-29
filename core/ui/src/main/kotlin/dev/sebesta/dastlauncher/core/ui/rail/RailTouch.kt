package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import dev.sebesta.dastlauncher.core.designsystem.motion.motionDurationScale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Stable
internal class RailTouch(private val scope: CoroutineScope) {
    private var target by mutableFloatStateOf(0f)
    private var lag by mutableFloatStateOf(0f)
    val travel: Float get() = target - lag

    private var otherSide: RailLayout? = null
    private var lagJob: Job? = null

    fun begin(touched: RailLayout?, home: RailLayout) {
        lagJob?.cancel()
        target = 0f
        lag = 0f
        otherSide = touched?.takeIf { it.thumbSide != home.thumbSide }
    }

    fun wavePull(home: RailLayout, x: Float, restInset: Float): Float =
        if (otherSide == null) home.edgeDistance(x) else restInset

    fun inward(home: RailLayout, x: Float): Float = (otherSide ?: home).inwardBeyondStrip(x)

    fun push(home: RailLayout, y: Float) {
        target = home.travelFor(y, target)
    }

    fun catchUp(home: RailLayout, y: Float, spec: AnimationSpec<Float>?) = moveTo(home.travelFor(y, target), spec)

    fun end(spec: AnimationSpec<Float>?) = moveTo(0f, spec)

    private fun moveTo(next: Float, spec: AnimationSpec<Float>?) {
        lagJob?.cancel()
        lag = next - travel
        target = next
        if (lag == 0f) return
        lagJob = scope.launch {
            if (spec == null || coroutineContext.motionDurationScale() <= 0f) {
                lag = 0f
            } else {
                animate(lag, 0f, animationSpec = spec) { value, _ -> lag = value }
            }
        }
    }
}
