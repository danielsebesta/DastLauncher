package dev.sebesta.dastlauncher.core.designsystem.motion

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

@Composable
fun expressiveSpatialSpec(): FiniteAnimationSpec<Float> =
    motionSchemeFor(expressive = true, reducedMotion = DastTheme.reducedMotion).defaultSpatialSpec()
