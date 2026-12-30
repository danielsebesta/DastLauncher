package dev.sebesta.dastlauncher.feature.home.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.feature.home.HomeBlockEvent
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import kotlin.math.roundToInt

@Composable
internal fun BlockMoveOverlay(
    metrics: HomeMetrics,
    preferences: HomePreferences,
    offsetDp: () -> Float,
    onOffsetChange: (Float) -> Unit,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val currentOnEvent by rememberUpdatedState(onEvent)
    val moveBy = { pixels: Float ->
        val from = metrics.blockRange.clamp(offsetDp() * density.density)
        onOffsetChange(metrics.blockRange.clamp(from + pixels) / density.density)
    }
    val store = { currentOnEvent(HomeBlockEvent.Moved(offsetDp().roundToInt())) }
    BackHandler { currentOnEvent(HomeBlockEvent.Done) }
    Box(modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { currentOnEvent(HomeBlockEvent.Done) } })
        BlockMoveBar(
            thumbSide = preferences.thumbSide,
            stripWidthDp = preferences.railWidthDp,
            actions = BlockMoveActions(
                onDrag = moveBy,
                onDragEnd = store,
                onStep = { direction ->
                    moveBy(direction * with(density) { HomeTokens.BlockMoveStep.toPx() })
                    store()
                },
                onReset = {
                    onOffsetChange(restingBlockOffsetDp(metrics.compactHeight).toFloat())
                    currentOnEvent(HomeBlockEvent.Reset)
                },
                onDone = { currentOnEvent(HomeBlockEvent.Done) },
            ),
            modifier = Modifier.offset {
                val line = metrics.topLine - metrics.headerGap / 2f
                IntOffset(0, (line - Sizes.MinTouchTarget.toPx() / 2f).roundToInt())
            },
        )
    }
}
