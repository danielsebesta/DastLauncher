package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightBounds
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightResize
import dev.sebesta.dastlauncher.feature.widgets.R
import kotlin.math.roundToInt

/**
 * The resize outline around the widget (widgets spec rule 17): top and bottom handles drag the height with immediate
 * preview, snapped to the stepper grid with a haptic tick per step and clamped to [bounds], committed when the drag
 * settles; the stepper buttons do the same in 16 dp steps for anyone who cannot drag. [content] draws the widget at
 * the preview height, so the provider is told the new size through the host view's own size reporting when the drag
 * ends and on each stepper tap.
 */
@Composable
internal fun WidgetResizeFrame(
    currentHeightDp: Int,
    bounds: WidgetHeightBounds,
    onHeightChange: (Int) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (heightDp: Int) -> Unit,
) {
    var previewHeightDp by remember(currentHeightDp, bounds) {
        mutableIntStateOf(bounds.clamp(currentHeightDp))
    }
    var dragBaseDp by remember { mutableIntStateOf(previewHeightDp) }
    var dragAccumPx by remember { mutableFloatStateOf(0f) }
    var activeSign by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current.density
    val haptics = LocalHapticFeedback.current
    val increaseLabel = stringResource(R.string.widgets_resize_increase)
    val decreaseLabel = stringResource(R.string.widgets_resize_decrease)

    fun settle() {
        activeSign = 0
        if (previewHeightDp != currentHeightDp) onHeightChange(previewHeightDp)
    }
    fun onDragStart(sign: Int) {
        activeSign = sign
        dragBaseDp = previewHeightDp
        dragAccumPx = 0f
    }
    val onDragDelta: (Float) -> Unit = { deltaPx ->
        dragAccumPx += deltaPx
        val raw = dragBaseDp + (dragAccumPx / density).roundToInt()
        val snapped = WidgetHeightResize.snap(raw, bounds)
        if (snapped != previewHeightDp) {
            previewHeightDp = snapped
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        }
    }
    val onDragCancel: () -> Unit = {
        activeSign = 0
        previewHeightDp = bounds.clamp(currentHeightDp)
    }
    fun commit(next: Int) {
        previewHeightDp = next
        onHeightChange(next)
    }
    fun stepBy(deltaSteps: Int): Boolean {
        val next = WidgetHeightResize.step(previewHeightDp, deltaSteps, bounds)
        if (next == previewHeightDp) return false
        commit(next)
        return true
    }
    val handle: @Composable (Int) -> Unit = { sign ->
        ResizeHandle(
            sign = sign,
            active = activeSign == sign,
            onDragStart = { onDragStart(sign) },
            onDragDelta = onDragDelta,
            onDragEnd = ::settle,
            onDragCancel = onDragCancel,
        )
    }

    Column(modifier) {
        Box(
            Modifier
                .border(Sizes.StrokeThick, MaterialTheme.colorScheme.primary)
                .semantics {
                    customActions = listOf(
                        CustomAccessibilityAction(increaseLabel) { stepBy(1) },
                        CustomAccessibilityAction(decreaseLabel) { stepBy(-1) },
                    )
                },
        ) {
            Column {
                handle(TOP_HANDLE_SIGN)
                content(previewHeightDp)
                handle(BOTTOM_HANDLE_SIGN)
            }
        }
        ResizeControls(
            previewHeightDp = previewHeightDp,
            bounds = bounds,
            onHeightChange = ::commit,
            onDone = onDone,
        )
    }
}

/** The stepper buttons and the current height: the non-drag way to resize, in 16 dp steps. */
@Composable
private fun ResizeControls(
    previewHeightDp: Int,
    bounds: WidgetHeightBounds,
    onHeightChange: (Int) -> Unit,
    onDone: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StepperButton(
            label = stringResource(R.string.widgets_resize_decrease),
            icon = Icons.Outlined.Remove,
            enabled = previewHeightDp > bounds.minDp,
        ) {
            onHeightChange(WidgetHeightResize.step(previewHeightDp, -1, bounds))
        }
        Text(
            text = stringResource(R.string.widgets_resize_height_dp, previewHeightDp),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        StepperButton(
            label = stringResource(R.string.widgets_resize_increase),
            icon = Icons.Outlined.Add,
            enabled = previewHeightDp < bounds.maxDp,
        ) {
            onHeightChange(WidgetHeightResize.step(previewHeightDp, 1, bounds))
        }
        TextButton(onClick = onDone, modifier = Modifier.heightIn(min = Sizes.MinTouchTarget)) {
            Text(text = stringResource(R.string.widgets_resize_done))
        }
    }
}

@Composable
private fun ResizeHandle(
    sign: Int,
    active: Boolean,
    onDragStart: () -> Unit,
    onDragDelta: (Float) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.MinTouchTarget)
            .clearAndSetSemantics {}
            .pointerInput(sign) {
                detectVerticalDragGestures(
                    onDragStart = { onDragStart() },
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragCancel,
                ) { change, dragAmount ->
                    change.consume()
                    onDragDelta(sign * dragAmount)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .fillMaxWidth(if (active) HANDLE_BAR_ACTIVE_FRACTION else HANDLE_BAR_FRACTION)
                .height(if (active) Sizes.StrokeThick * 2 else Sizes.StrokeThick)
                .background(
                    if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                ),
        )
    }
}

@Composable
private fun StepperButton(label: String, icon: ImageVector, enabled: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(Sizes.MinTouchTarget)) {
        Icon(imageVector = icon, contentDescription = label)
    }
}

private const val TOP_HANDLE_SIGN = -1
private const val BOTTOM_HANDLE_SIGN = 1
private const val HANDLE_BAR_FRACTION = 0.35f
private const val HANDLE_BAR_ACTIVE_FRACTION = 0.5f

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
