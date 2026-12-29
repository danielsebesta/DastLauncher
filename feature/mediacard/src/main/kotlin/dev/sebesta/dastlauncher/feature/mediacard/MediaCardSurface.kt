package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.ProvideScrimContentColors
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.sign

@Composable
internal fun MediaCardSurface(
    resetKey: Any,
    shown: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val offset = remember { Animatable(0f) }
    var widthPx by remember { mutableFloatStateOf(0f) }
    val scope = rememberCoroutineScope()
    val haptics = rememberDastHaptics()
    val dismiss by rememberUpdatedState(onDismiss)
    val reducedMotion by rememberUpdatedState(DastTheme.reducedMotion)
    val settleSpec by rememberUpdatedState(MaterialTheme.motionScheme.fastSpatialSpec<Float>())
    val currentShown by rememberUpdatedState(shown)
    var travelled by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(resetKey, shown) {
        if (shown) {
            travelled = 0f
            offset.snapTo(0f)
        }
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { widthPx = it.width.toFloat() }
            .graphicsLayer {
                translationX = offset.value
                compositingStrategy = CompositingStrategy.ModulateAlpha
                alpha = mediaSwipeAlpha(offset.value, widthPx)
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { travelled = offset.value },
                    onDragEnd = {
                        scope.launch {
                            if (offset.settle(widthPx, reducedMotion, settleSpec)) {
                                dismiss()
                                val hidden =
                                    withTimeoutOrNull(HIDE_MILLIS) { snapshotFlow { currentShown }.first { !it } }
                                if (hidden == null) offset.moveTo(0f, reducedMotion, settleSpec)
                            }
                        }
                    },
                    onDragCancel = { scope.launch { offset.moveTo(0f, reducedMotion, settleSpec) } },
                ) { change, amount ->
                    change.consume()
                    val wasPast = mediaSwipeDismisses(travelled, widthPx)
                    travelled += amount
                    if (!wasPast && mediaSwipeDismisses(travelled, widthPx)) {
                        haptics.perform(DastHaptic.GestureThreshold)
                    }
                    scope.launch { offset.snapTo(offset.value + amount) }
                }
            },
        shape = MaterialTheme.shapes.large.copy(
            bottomStart = MaterialTheme.shapes.extraSmall.bottomStart,
            bottomEnd = MaterialTheme.shapes.extraSmall.bottomEnd,
        ),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        ProvideScrimContentColors(onScrim = true) { Box(content = content) }
    }
}

private const val HIDE_MILLIS = 500L

private suspend fun Animatable<Float, AnimationVector1D>.settle(
    widthPx: Float,
    reducedMotion: Boolean,
    spec: FiniteAnimationSpec<Float>,
): Boolean {
    val dismissed = mediaSwipeDismisses(value, widthPx)
    moveTo(if (dismissed) sign(value) * widthPx else 0f, reducedMotion, spec)
    return dismissed
}

private suspend fun Animatable<Float, AnimationVector1D>.moveTo(
    target: Float,
    reducedMotion: Boolean,
    spec: FiniteAnimationSpec<Float>,
) {
    if (reducedMotion) snapTo(target) else animateTo(target, spec)
}
