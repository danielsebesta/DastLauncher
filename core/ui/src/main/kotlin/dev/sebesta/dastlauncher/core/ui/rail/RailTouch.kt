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
    var travel by mutableFloatStateOf(0f)
        private set

    private var otherSide: RailLayout? = null
    private var returnJob: Job? = null

    fun begin(touched: RailLayout?, home: RailLayout) {
        returnJob?.cancel()
        travel = 0f
        otherSide = touched?.takeIf { it.thumbSide != home.thumbSide }
    }

    fun wavePull(home: RailLayout, x: Float, restInset: Float): Float =
        if (otherSide == null) home.edgeDistance(x) else restInset

    fun inward(home: RailLayout, x: Float): Float = (otherSide ?: home).inwardBeyondStrip(x)

    fun push(home: RailLayout, y: Float) {
        travel = home.travelFor(y, travel)
    }

    fun end(spec: AnimationSpec<Float>?) {
        returnJob?.cancel()
        returnJob = scope.launch {
            if (spec == null || coroutineContext.motionDurationScale() <= 0f) {
                travel = 0f
            } else {
                animate(travel, 0f, animationSpec = spec) { value, _ -> travel = value }
            }
        }
    }
}
