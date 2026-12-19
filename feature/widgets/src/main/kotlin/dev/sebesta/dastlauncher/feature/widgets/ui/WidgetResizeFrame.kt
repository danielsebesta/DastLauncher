package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightBounds
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightResize
import dev.sebesta.dastlauncher.feature.widgets.R
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * The resize outline around the widget (widgets spec rule 17), a rounded frame with a round grip on the top and bottom
 * edges as the system draws it. The edges follow the finger with no
 * slop and no snapping, so the widget grows and shrinks under it like a system widget. When the finger lifts the
 * height settles on the resize grid with one haptic tick, and after a short idle the height is saved and resizing
 * ends by itself; touching an edge again keeps it open. For anyone who cannot drag, the outline offers the custom
 * accessibility actions "Increase height" and "Decrease height", each saved at once. [content] draws the widget at
 * the preview height, so the provider is told the new size through the host view's own size reporting when it is
 * saved. [onBoundsChange] hears where the frame and its grips are in the window while it is open, and null when it
 * closes, so home can leave every touch on them to the frame.
 */
@Composable
internal fun WidgetResizeFrame(
    currentHeightDp: Int,
    bounds: WidgetHeightBounds,
    onHeightChange: (Int) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    onBoundsChange: (Rect?) -> Unit = {},
    content: @Composable (heightDp: Int) -> Unit,
) {
    var previewHeightDp by remember(currentHeightDp, bounds) {
        mutableIntStateOf(bounds.clamp(currentHeightDp))
    }
    var dragBaseDp by remember { mutableIntStateOf(previewHeightDp) }
    var dragAccumPx by remember { mutableFloatStateOf(0f) }
    var activeSign by remember { mutableIntStateOf(0) }
    var interactions by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current.density
    val haptics = LocalHapticFeedback.current
    val increaseLabel = stringResource(R.string.widgets_resize_increase)
    val decreaseLabel = stringResource(R.string.widgets_resize_decrease)

    val saveHeight by rememberUpdatedState(onHeightChange)
    val finish by rememberUpdatedState(onDone)
    LaunchedEffect(interactions, activeSign) {
        if (activeSign != 0) return@LaunchedEffect
        delay(if (interactions == 0) IDLE_BEFORE_TOUCH_MS else IDLE_AFTER_RELEASE_MS)
        if (previewHeightDp != currentHeightDp) saveHeight(previewHeightDp)
        finish()
    }

    fun settle() {
        val snapped = WidgetHeightResize.snap(previewHeightDp, bounds)
        if (snapped != previewHeightDp) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        previewHeightDp = snapped
        activeSign = 0
        interactions++
    }
    fun onDragStart(sign: Int) {
        activeSign = sign
        dragBaseDp = previewHeightDp
        dragAccumPx = 0f
    }
    // The distance comes in window space from where the finger went down: the grip moves with the edge it drags,
    // so a distance measured inside the grip would shrink to nothing as the edge followed the finger.
    val onDragTo: (Float) -> Unit = { travelPx ->
        dragAccumPx = travelPx
        previewHeightDp = bounds.clamp(dragBaseDp + (dragAccumPx / density).roundToInt())
    }
    fun stepBy(deltaSteps: Int): Boolean {
        val next = WidgetHeightResize.step(previewHeightDp, deltaSteps, bounds)
        if (next == previewHeightDp) return false
        previewHeightDp = next
        saveHeight(next)
        interactions++
        return true
    }
    val handle: @Composable BoxScope.(Int, Modifier) -> Unit = { sign, handleModifier ->
        ResizeHandle(
            modifier = handleModifier,
            sign = sign,
            active = activeSign == sign,
            onDragStart = { onDragStart(sign) },
            onDragTo = onDragTo,
            onDragEnd = ::settle,
        )
    }

    // The frame and its grips are the frame's alone while it is open: home's touch arbiter is told where they are,
    // so a drag on a grip resizes and is never taken for a scroll, a swipe or a long-press on home or the widget.
    val reportBounds by rememberUpdatedState(onBoundsChange)
    DisposableEffect(Unit) { onDispose { reportBounds(null) } }
    Box(
        modifier
            .onGloballyPositioned { reportBounds(it.boundsInWindow()) }
            .padding(vertical = Sizes.MinTouchTarget / 2)
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction(increaseLabel) { stepBy(1) },
                    CustomAccessibilityAction(decreaseLabel) { stepBy(-1) },
                )
            },
    ) {
        val outline = MaterialTheme.shapes.large
        Box(Modifier.clip(outline).border(Sizes.StrokeThick * 2, MaterialTheme.colorScheme.primary, outline)) {
            content(previewHeightDp)
        }
        handle(TOP_HANDLE_SIGN, Modifier.align(Alignment.TopCenter).offset(y = -Sizes.MinTouchTarget / 2))
        handle(BOTTOM_HANDLE_SIGN, Modifier.align(Alignment.BottomCenter).offset(y = Sizes.MinTouchTarget / 2))
    }
}

/** A round grip centred on an edge, like the system's: a 48 dp target that is wider than the dot it shows. */
@Composable
private fun ResizeHandle(
    sign: Int,
    active: Boolean,
    onDragStart: () -> Unit,
    onDragTo: (Float) -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var coordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    Box(
        modifier = modifier
            .size(width = Sizes.MinTouchTarget * 2, height = Sizes.MinTouchTarget)
            .onGloballyPositioned { coordinates = it }
            .clearAndSetSemantics { testTag = if (sign == TOP_HANDLE_SIGN) TOP_HANDLE_TAG else BOTTOM_HANDLE_TAG }
            .pointerInput(sign) {
                fun windowY(local: Offset): Float =
                    coordinates?.takeIf { it.isAttached }?.localToWindow(local)?.y ?: local.y
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    val startY = windowY(down.position)
                    onDragStart()
                    while (true) {
                        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed) break
                        change.consume()
                        onDragTo(sign * (windowY(change.position) - startY))
                    }
                    onDragEnd()
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(if (active) Sizes.RowIcon else Sizes.ProfileBadge)
                .background(MaterialTheme.colorScheme.primary, CircleShape),
        )
    }
}

internal const val TOP_HANDLE_TAG = "widget-resize-top"
internal const val BOTTOM_HANDLE_TAG = "widget-resize-bottom"
private const val TOP_HANDLE_SIGN = -1
private const val BOTTOM_HANDLE_SIGN = 1

/** How long the outline waits for a first touch, and then for the next one, before it saves and closes. */
private const val IDLE_BEFORE_TOUCH_MS = 8000L
private const val IDLE_AFTER_RELEASE_MS = 1000L

@Preview(widthDp = 360)
@Composable
private fun WidgetResizeFramePreview() {
    DastLauncherTheme {
        WidgetResizeFrame(
            currentHeightDp = 120,
            bounds = WidgetHeightBounds(minDp = 64, maxDp = 240),
            onHeightChange = {},
            onDone = {},
        ) { heightDp ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(heightDp.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            )
        }
    }
}
