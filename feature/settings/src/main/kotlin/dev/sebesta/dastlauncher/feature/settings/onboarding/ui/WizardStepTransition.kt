package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.togetherWith
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialSlideInHorizontally
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialSlideOutHorizontally
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardStep

@Composable
internal fun WizardStepTransition(
    step: WizardStep,
    modifier: Modifier = Modifier,
    content: @Composable (WizardStep) -> Unit,
) {
    val reducedMotion = DastTheme.reducedMotion
    val endSign = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    AnimatedContent(
        targetState = step,
        modifier = modifier,
        transitionSpec = {
            val travel = targetState.compareTo(initialState).coerceIn(-1, 1) * endSign
            if (reducedMotion) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                spatialSlideInHorizontally(effects, spatial) { width -> travel * width / TRAVEL_DIVISOR } togetherWith
                    spatialSlideOutHorizontally(effects, spatial) { width -> -travel * width / TRAVEL_DIVISOR }
            }
        },
        label = "wizard step",
    ) { shown -> content(shown) }
}

private const val TRAVEL_DIVISOR = 4

@Preview
@Composable
private fun WizardStepTransitionPreview() {
    DastLauncherTheme { WizardStepTransition(WizardStep.Welcome) { Text(it.name) } }
}
