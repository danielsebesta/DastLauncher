package dev.sebesta.dastlauncher.feature.home.returning

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import dev.sebesta.dastlauncher.core.designsystem.motion.motionDurationScale
import dev.sebesta.dastlauncher.core.ui.launch.LaunchEcho
import dev.sebesta.dastlauncher.core.ui.launch.LaunchIcons
import kotlin.coroutines.coroutineContext

internal class HomeReturnMotion(
    private val icons: LaunchIcons,
    private val carrier: IconCarrier? = null,
    private val serialOf: (GestureNavContract) -> Long,
) {
    val arrival = Animatable(1f)

    var reducedMotion = false

    private val finish = LandingFinish()
    private var landing: IconLanding? = null

    private var stopped = false

    fun onContract(contract: GestureNavContract) {
        landing = IconLanding(icons, contract, serialOf(contract), finish)
    }

    suspend fun onStopped(screenOff: Boolean) {
        stopped = true
        landing = null
        if (screenOff) icons.forgetLaunch()
        arrival.snapTo(1f)
        icons.echo.rest()
    }

    suspend fun onResumed(settle: FiniteAnimationSpec<Float>) {
        val launch = icons.takeLaunch()
        val answered = landing?.also { landing = null }?.land(carrier.takeUnless { reducedMotion })
        val returned = stopped.also { stopped = false }
        when {
            answered != null -> bounce(answered)

            launch != null && returned -> {
                bounce(launch.target)
                settle(settle)
            }
        }
    }

    private fun bounce(target: Any?) {
        if (!reducedMotion) icons.echo.request(target, LaunchEcho.Kind.Returned)
    }

    private suspend fun settle(spec: FiniteAnimationSpec<Float>) {
        if (reducedMotion || coroutineContext.motionDurationScale() <= 0f) return
        arrival.snapTo(0f)
        arrival.animateTo(1f, spec)
    }
}
