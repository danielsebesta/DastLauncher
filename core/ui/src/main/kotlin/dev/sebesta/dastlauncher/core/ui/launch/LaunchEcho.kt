package dev.sebesta.dastlauncher.core.ui.launch

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.sebesta.dastlauncher.core.designsystem.motion.motionDurationScale
import kotlin.coroutines.coroutineContext

@Stable
class LaunchEcho {
    private val scale = Animatable(1f)

    private var target: Any? by mutableStateOf(null)

    var request: Request? by mutableStateOf(null)
        private set

    fun request(target: Any?, kind: Kind) {
        if (target != null) request = Request(target, kind)
    }

    internal fun scaleOf(target: Any): Float = if (this.target == target) scale.value else 1f

    suspend fun play(request: Request, spec: FiniteAnimationSpec<Float>) {
        rest()
        if (coroutineContext.motionDurationScale() <= 0f) return
        target = request.target
        scale.animateTo(1f, spec, initialVelocity = request.kind.velocity)
        target = null
    }

    suspend fun rest() {
        scale.snapTo(1f)
        target = null
    }

    class Request internal constructor(internal val target: Any, internal val kind: Kind)

    enum class Kind(internal val velocity: Float) {
        Launched(velocity = -5f),
        Returned(velocity = 3f),
    }
}
