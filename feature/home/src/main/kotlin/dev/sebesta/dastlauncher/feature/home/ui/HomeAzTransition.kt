package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.core.animate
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
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

internal enum class AzClosePhase {
    Idle,
    Exiting,
    Dropping,
}

@Stable
internal class HomeAzTransition(private val scope: CoroutineScope) {
    val exit = mutableFloatStateOf(0f)
    val homeDrop = mutableFloatStateOf(1f)
    val homeDropAlpha = mutableFloatStateOf(1f)

    var phase by mutableStateOf(AzClosePhase.Idle)
        private set

    private var job: Job? = null

    val active: Boolean get() = phase != AzClosePhase.Idle

    val showingAz: Boolean get() = phase == AzClosePhase.Exiting

    fun start(onExitComplete: () -> Unit) {
        job?.cancel()
        job = null
        phase = AzClosePhase.Exiting
        exit.floatValue = 0f
        homeDrop.floatValue = 0f
        homeDropAlpha.floatValue = 0f
        job = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            if (coroutineContext.motionDurationScale() <= 0f) {
                exit.floatValue = 1f
                homeDrop.floatValue = 1f
                homeDropAlpha.floatValue = 1f
                onExitComplete()
                phase = AzClosePhase.Idle
                return@launch
            }
            coroutineScope {
                launch {
                    animate(0f, 1f, animationSpec = HomeMotionDefaults.azExitEffectsSpec()) { value, _ ->
                        exit.floatValue = value
                    }
                    exit.floatValue = 1f
                    onExitComplete()
                    phase = AzClosePhase.Dropping
                }
                launch {
                    animate(0f, 1f, animationSpec = HomeMotionDefaults.homeDropSpatialSpec()) { value, _ ->
                        homeDrop.floatValue = value
                    }
                    homeDrop.floatValue = 1f
                }
                launch {
                    animate(0f, 1f, animationSpec = HomeMotionDefaults.homeDropEffectsSpec()) { value, _ ->
                        homeDropAlpha.floatValue = value
                    }
                    homeDropAlpha.floatValue = 1f
                }
            }
            phase = AzClosePhase.Idle
        }
    }

    fun cancel() {
        job?.cancel()
        job = null
        phase = AzClosePhase.Idle
        exit.floatValue = 0f
        homeDrop.floatValue = 1f
        homeDropAlpha.floatValue = 1f
    }
}
