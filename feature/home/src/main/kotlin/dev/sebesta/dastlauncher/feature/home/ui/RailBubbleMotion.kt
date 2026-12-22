package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Stable
import dev.sebesta.dastlauncher.core.designsystem.motion.motionDurationScale
import dev.sebesta.dastlauncher.feature.home.rail.BubblePath
import dev.sebesta.dastlauncher.feature.home.rail.BubbleSide
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Stable
internal class RailBubbleMotion(private val scope: CoroutineScope, private val haptics: RailHaptics) {
    var path: BubblePath = BubblePath.None

    private val side = BubbleSide()
    private var hopJob: Job? = null
    private var popJob: Job? = null

    val hop = Animatable(0f)
    val pop = Animatable(0f)

    fun start() {
        side.reset()
        moveTo(0f, spec = null)
    }

    fun end() = side.reset()

    fun follow(edgeDistance: Float, diameter: Float, safeWidth: Float, spec: AnimationSpec<Float>?) {
        if (diameter <= 0f ||
            !side.update(edgeDistance, path.coveredFrom(safeWidth, diameter), path.returnCushion)
        ) {
            return
        }
        moveTo(if (side.behindFinger) 1f else 0f, spec)
        haptics.hop()
    }

    fun popOnce(spec: AnimationSpec<Float>?) {
        if (spec == null) return
        popJob?.cancel()
        popJob = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            if (coroutineContext.motionDurationScale() > 0f) {
                pop.animateTo(0f, spec, initialVelocity = POP_VELOCITY)
            }
        }
    }

    private fun moveTo(target: Float, spec: AnimationSpec<Float>?) {
        hopJob?.cancel()
        hopJob = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            if (spec == null || coroutineContext.motionDurationScale() <= 0f) {
                hop.snapTo(target)
            } else {
                hop.animateTo(target, spec)
            }
        }
    }

    private companion object {
        const val POP_VELOCITY = 60f
    }
}
