package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.core.designsystem.shape.systemWidgetShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightBounds
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightResize
import dev.sebesta.dastlauncher.feature.widgets.R
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
internal fun WidgetResizeFrame(
    resizing: Boolean,
    heightDp: Int,
    bounds: WidgetHeightBounds?,
    onHeightChange: (Int) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    outlinePadding: PaddingValues = PaddingValues(),
    onBoundsChange: (Rect?) -> Unit = {},
    endsWhenGone: Boolean = false,
    content: @Composable () -> Unit,
) {
    val state = rememberWidgetResizeState()
    val limits = bounds.takeIf { resizing }
    val presence = animateFloatAsState(
        targetValue = if (limits != null) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "resize outline",
    )
    val outlined by remember { derivedStateOf { presence.value > 0f } }
    ResizeSession(state, limits != null, heightDp, onHeightChange, onDone, endsWhenGone)
    val reportBounds by rememberUpdatedState(onBoundsChange)
    DisposableEffect(limits != null) { onDispose { reportBounds(null) } }
    val reach = with(LocalDensity.current) { (Sizes.MinTouchTarget / 2).toPx() }
    Box(
        modifier = Modifier
            .zIndex(if (state.holdsHeight) 1f else 0f)
            .then(modifier)
            .then(with(state) { Modifier.heldHeight() })
            .onGloballyPositioned {
                if (limits != null) {
                    val shown = it.boundsInWindow()
                    reportBounds(shown.copy(top = shown.top - reach, bottom = shown.bottom + reach))
                }
            }
            .then(if (limits != null) Modifier.resizeActions(state, limits, onHeightChange) else Modifier),
        propagateMinConstraints = true,
    ) {
        content()
        if (outlined || limits != null) {
            Box(
                Modifier.matchParentSize().padding(outlinePadding).graphicsLayer {
                    compositingStrategy = CompositingStrategy.ModulateAlpha
                    alpha = presence.value
                },
            ) {
                Box(
                    Modifier.fillMaxSize().border(
                        width = Sizes.StrokeThick * 2,
                        color = MaterialTheme.colorScheme.primary,
                        shape = systemWidgetShape(),
                    ),
                )
                if (limits != null) Handles(state, limits)
            }
        }
    }
}

@Composable
private fun ResizeSession(
    state: WidgetResizeState,
    resizing: Boolean,
    heightDp: Int,
    onHeightChange: (Int) -> Unit,
    onDone: () -> Unit,
    endsWhenGone: Boolean,
) {
    val savedDp by rememberUpdatedState(heightDp)
    val save by rememberUpdatedState(onHeightChange)
    val finish by rememberUpdatedState(onDone)
    fun end() {
        if (state.chosenDp != savedDp) save(state.chosenDp)
        finish()
    }
    val open by rememberUpdatedState(resizing)
    DisposableEffect(endsWhenGone) { onDispose { if (endsWhenGone && open) end() } }
    LaunchedEffect(resizing) { if (resizing) state.begin() }
    LaunchedEffect(resizing, heightDp) {
        if (resizing) {
            if (state.grip == null) state.hold(heightDp)
        } else if (state.holdsHeight) {
            if (state.chosenDp != heightDp) delay(SAVE_WAIT_MS)
            state.letGo()
        }
    }
    LaunchedEffect(resizing, state.touches, state.grip) {
        if (!resizing || state.grip != null) return@LaunchedEffect
        delay(if (state.touches == 0) IDLE_BEFORE_TOUCH_MS else IDLE_AFTER_RELEASE_MS)
        end()
    }
    BackHandler(enabled = resizing) { end() }
}

@Composable
private fun Modifier.resizeActions(
    state: WidgetResizeState,
    bounds: WidgetHeightBounds,
    onHeightChange: (Int) -> Unit,
): Modifier {
    val increaseLabel = stringResource(R.string.widgets_resize_increase)
    val decreaseLabel = stringResource(R.string.widgets_resize_decrease)
    val density = LocalDensity.current
    fun stepBy(steps: Int): Boolean {
        val next = WidgetHeightResize.step(state.chosenDp, steps, bounds)
        if (next == state.chosenDp) return false
        state.settleAt(next, with(density) { next.dp.toPx() })
        onHeightChange(next)
        return true
    }
    return semantics {
        customActions = listOf(
            CustomAccessibilityAction(increaseLabel) { stepBy(1) },
            CustomAccessibilityAction(decreaseLabel) { stepBy(-1) },
        )
    }
}

@Composable
private fun BoxScope.Handles(state: WidgetResizeState, bounds: WidgetHeightBounds) {
    val density = LocalDensity.current
    val haptics = rememberDastHaptics()
    val limitsPx = with(density) { bounds.minDp.dp.toPx()..bounds.maxDp.dp.toPx() }
    fun release() {
        val exactDp = with(density) { state.heightPx.toDp().value }
        val snapped = WidgetHeightResize.snap(exactDp.roundToInt(), bounds)
        if (snapped != state.chosenDp) haptics.perform(DastHaptic.Snap)
        state.settleAt(snapped, with(density) { snapped.dp.toPx() })
    }
    ResizeGrip.entries.forEach { grip ->
        ResizeHandle(
            grip = grip,
            active = state.grip == grip,
            onGrab = { state.grab(grip) },
            onDrag = { travel -> state.drag(travel, limitsPx) },
            onRelease = ::release,
            modifier = Modifier
                .align(if (grip == ResizeGrip.Top) Alignment.TopCenter else Alignment.BottomCenter)
                .offset(y = Sizes.MinTouchTarget / 2 * grip.sign),
        )
    }
}

private const val IDLE_BEFORE_TOUCH_MS = 8000L
private const val IDLE_AFTER_RELEASE_MS = 1000L
private const val SAVE_WAIT_MS = 1000L

@Preview(widthDp = 360, heightDp = 240)
@Composable
private fun WidgetResizeFramePreview() {
    DastLauncherTheme {
        Box(contentAlignment = Alignment.Center) {
            WidgetResizeFrame(
                resizing = true,
                heightDp = 120,
                bounds = WidgetHeightBounds(minDp = 64, maxDp = 240),
                onHeightChange = {},
                onDone = {},
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {}
            }
        }
    }
}
