package dev.sebesta.dastlauncher.core.designsystem.motion

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.updateTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

@Composable
fun <T : Any> RetainedAnimatedVisibility(
    value: T?,
    enter: EnterTransition,
    exit: ExitTransition,
    modifier: Modifier = Modifier,
    label: String = "RetainedAnimatedVisibility",
    content: @Composable (T) -> Unit,
) {
    var retained by remember { mutableStateOf(value) }
    if (value != null) retained = value
    val visibleState = remember { MutableTransitionState(value != null) }
    SideEffect { visibleState.targetState = value != null }
    if (value == null && visibleState.isIdle && !visibleState.currentState) {
        SideEffect { retained = null }
    }
    val active = retained ?: return
    AnimatedVisibility(
        visibleState = visibleState,
        modifier = modifier,
        enter = enter,
        exit = exit,
        label = label,
    ) {
        content(active)
    }
}

@Composable
fun <K : Any, S> AnimatedStateContent(
    state: S,
    key: (S) -> K,
    transitionSpec: AnimatedContentTransitionScope<K>.() -> ContentTransform,
    modifier: Modifier = Modifier,
    label: String = "AnimatedStateContent",
    content: @Composable (K, S) -> Unit,
) {
    val targetKey = key(state)
    val retained = remember { HashMap<K, S>() }
    SideEffect { retained[targetKey] = state }
    val transition = updateTransition(targetState = targetKey, label = label)
    if (!transition.isRunning && transition.currentState == transition.targetState) {
        SideEffect { retained.keys.retainAll(setOf(transition.targetState)) }
    }
    transition.AnimatedContent(
        modifier = modifier,
        transitionSpec = transitionSpec,
    ) { phase ->
        val shown = if (phase == targetKey) state else retained[phase] ?: state
        content(phase, shown)
    }
}
