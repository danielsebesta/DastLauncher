package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Stable
import dev.sebesta.dastlauncher.core.designsystem.motion.motionDurationScale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Stable
class RailBubbleMotion(private val scope: CoroutineScope, private val haptics: RailHaptics) {
    var path: BubblePath = BubblePath.None

    private val side = RailBubbleDodge()
    private var dodgeJob: Job? = null
    private var popJob: Job? = null

    val dodge = Animatable(0f)
    val pop = Animatable(0f)

    fun start() {
        side.reset()
        moveTo(0f, spec = null)
    }

    fun end(spec: AnimationSpec<Float>?) {
        side.reset()
        moveTo(0f, spec)
    }

    fun follow(edgeDistance: Float, wavePeak: Float, diameter: Float, spec: AnimationSpec<Float>?, tick: Boolean) {
        if (!(diameter > 0f) || !side.update(edgeDistance, wavePeak, path.letterGap, diameter)) return
        moveTo(if (side.dodging) 1f else 0f, spec)
        if (tick) haptics.hop()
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
        dodgeJob?.cancel()
        dodgeJob = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            if (spec == null || coroutineContext.motionDurationScale() <= 0f) {
                dodge.snapTo(target)
            } else {
                dodge.animateTo(target, spec)
            }
        }
    }

    private companion object {
        const val POP_VELOCITY = 60f
    }
}
