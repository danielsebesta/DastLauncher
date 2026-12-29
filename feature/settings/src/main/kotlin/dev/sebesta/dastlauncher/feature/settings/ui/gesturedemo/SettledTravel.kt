package dev.sebesta.dastlauncher.feature.settings.ui.gesturedemo

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State

@Composable
internal fun settledTravel(travel: () -> Float): State<Float> {
    val current = travel()
    return animateFloatAsState(
        targetValue = current,
        animationSpec = if (current == 0f) MaterialTheme.motionScheme.fastEffectsSpec() else snap(),
        label = "gesture demo travel",
    )
}
