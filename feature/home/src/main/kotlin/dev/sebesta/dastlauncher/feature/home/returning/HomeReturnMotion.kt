package dev.sebesta.dastlauncher.feature.home.returning

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import dev.sebesta.dastlauncher.core.designsystem.motion.motionDurationScale
import dev.sebesta.dastlauncher.core.ui.launch.LaunchEcho
import dev.sebesta.dastlauncher.core.ui.launch.LaunchIcons
import kotlin.coroutines.coroutineContext
import kotlin.time.TimeSource

internal class HomeReturnMotion(
    private val icons: LaunchIcons,
    private val home: LandingHome,
    private val carrier: IconCarrier? = null,
    private val time: TimeSource = TimeSource.Monotonic,
    private val serialOf: (GestureNavContract) -> Long,
) {
    val arrival = Animatable(1f)

    var reducedMotion = false

    var isLanding = false
        private set

    private val finish = LandingFinish()
    private var stopped = false

    suspend fun onStopped(screenOff: Boolean) {
        stopped = true
        if (screenOff) icons.forgetLaunch()
        arrival.snapTo(1f)
        icons.echo.rest()
    }

    suspend fun onContract(contract: GestureNavContract, settle: FiniteAnimationSpec<Float>) {
        isLanding = true
        val landed = try {
            IconLanding(icons, home, contract, serialOf(contract), finish, time).land(
                carrier.takeUnless {
                    reducedMotion
                },
            )
        } finally {
            isLanding = false
        }
        if (landed == null) return settleAfterLaunch(settle, bounces = false)
        stopped = false
        icons.forgetLaunch()
        bounce(landed)
    }

    suspend fun onResumed(settle: FiniteAnimationSpec<Float>) {
        if (stopped && !home.layer.isKept && !home.isAtRest) home.rest()
        settleAfterLaunch(settle, bounces = true)
    }

    private suspend fun settleAfterLaunch(settle: FiniteAnimationSpec<Float>, bounces: Boolean) {
        val launch = icons.takeLaunch().takeIf { stopped }
        stopped = false
        if (launch != null && bounces) bounce(launch.target)
        settle(settle, fromSmaller = launch != null)
    }

    private fun bounce(target: Any?) {
        if (!reducedMotion) icons.echo.request(target, LaunchEcho.Kind.Returned)
    }

    private suspend fun settle(spec: FiniteAnimationSpec<Float>, fromSmaller: Boolean) {
        if (reducedMotion || coroutineContext.motionDurationScale() <= 0f) return arrival.snapTo(1f)
        if (fromSmaller) arrival.snapTo(0f)
        arrival.animateTo(1f, spec)
    }
}
