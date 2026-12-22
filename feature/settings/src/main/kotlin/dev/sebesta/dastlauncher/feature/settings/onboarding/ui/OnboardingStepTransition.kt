package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.togetherWith
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialSlideInHorizontally
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialSlideOutHorizontally
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

@Composable
internal fun OnboardingStepTransition(
    state: OnboardingUiState,
    content: @Composable (OnboardingUiState) -> Unit,
) {
    val reducedMotion = DastTheme.reducedMotion
    val endSign = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1
    ExpressiveMotion {
        val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
        val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
        AnimatedContent(
            targetState = state,
            contentKey = { it::class },
            transitionSpec = {
                val travel = onboardingTravel(initialState, targetState) * endSign
                if (travel == 0 || reducedMotion) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    spatialSlideInHorizontally(effects, spatial) { width ->
                        travel * width / TRAVEL_DIVISOR
                    } togetherWith
                        spatialSlideOutHorizontally(effects, spatial) { width -> -travel * width / TRAVEL_DIVISOR }
                }
            },
            label = "onboarding step",
        ) { step -> content(step) }
    }
}

internal fun onboardingTravel(from: OnboardingUiState, to: OnboardingUiState): Int {
    val start = from.position() ?: return 0
    val end = to.position() ?: return 0
    return end.compareTo(start)
}

private fun OnboardingUiState.position(): Int? = when (this) {
    is OnboardingUiState.Welcome -> 0
    OnboardingUiState.Ready -> 1
    OnboardingUiState.Picker -> 2
    OnboardingUiState.Loading, OnboardingUiState.Settings -> null
}

private const val TRAVEL_DIVISOR = 4

@Preview
@Composable
private fun OnboardingStepTransitionPreview() {
    DastLauncherTheme {
        OnboardingStepTransition(OnboardingUiState.Ready) { Text("Ready") }
    }
}
