package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import dev.sebesta.dastlauncher.core.designsystem.motion.motionDurationScale
import dev.sebesta.dastlauncher.feature.home.rail.SpringTracker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Stable
internal class FingerFollower(private val scope: CoroutineScope) {
    private val edgeSpring = SpringTracker()
    private val heightSpring = SpringTracker()
    private var targetEdge = 0f
    private var targetY = 0f
    private var damping = Spring.DampingRatioNoBouncy
    private var stiffness = Spring.StiffnessMedium
    private var running: Job? = null

    var edgeDistance by mutableFloatStateOf(0f)
        private set
    var y by mutableFloatStateOf(0f)
        private set

    fun snapTo(edgeDistance: Float, y: Float) {
        running?.cancel()
        targetEdge = edgeDistance
        targetY = y
        edgeSpring.snapTo(edgeDistance)
        heightSpring.snapTo(y)
        publish()
    }

    fun follow(edgeDistance: Float, y: Float, spec: AnimationSpec<Float>, instant: Boolean) {
        val spring = spec as? SpringSpec<Float>
        if (instant || spring == null) {
            snapTo(edgeDistance, y)
            return
        }
        targetEdge = edgeDistance
        targetY = y
        damping = spring.dampingRatio
        stiffness = spring.stiffness
        if (running?.isActive != true) running = scope.launch(start = CoroutineStart.UNDISPATCHED) { chase() }
    }

    private suspend fun chase() {
        val slowdown = kotlin.coroutines.coroutineContext.motionDurationScale()
        if (slowdown <= 0f) {
            edgeSpring.snapTo(targetEdge)
            heightSpring.snapTo(targetY)
            publish()
            return
        }
        var last = withFrameNanos { it }
        var settled = false
        while (!settled) {
            withFrameNanos { now ->
                val seconds = ((now - last) / NANOS_PER_SECOND / slowdown).coerceAtMost(LONGEST_STEP)
                last = now
                val edgeSettled = edgeSpring.advance(targetEdge, seconds, damping, stiffness)
                val heightSettled = heightSpring.advance(targetY, seconds, damping, stiffness)
                settled = edgeSettled && heightSettled
                publish()
            }
        }
    }

    private fun publish() {
        edgeDistance = edgeSpring.value
        y = heightSpring.value
    }

    private companion object {
        const val NANOS_PER_SECOND = 1_000_000_000f
        const val LONGEST_STEP = 0.032f
    }
}
