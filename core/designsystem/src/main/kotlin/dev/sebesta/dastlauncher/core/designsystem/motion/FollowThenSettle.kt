package dev.sebesta.dastlauncher.core.designsystem.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.collectLatest

@Composable
fun rememberFollowThenSettle(settleSpec: FiniteAnimationSpec<Float>, pull: () -> Float): State<Float> {
    val shown = remember { Animatable(0f) }
    val currentPull by rememberUpdatedState(pull)
    LaunchedEffect(shown, settleSpec) {
        snapshotFlow { currentPull() }.collectLatest { value ->
            if (value == 0f) shown.animateTo(0f, settleSpec) else shown.snapTo(value)
        }
    }
    return shown.asState()
}
