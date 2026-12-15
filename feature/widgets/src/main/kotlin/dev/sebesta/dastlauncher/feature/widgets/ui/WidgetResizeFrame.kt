package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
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
 * The resize outline around the widget (widgets spec rule 17): top and bottom handles drag the height, clamped to
 * [bounds] while dragging and committed when the drag settles; the stepper buttons do the same in 16 dp steps for
 * anyone who cannot drag. [content] draws the widget at the preview height, so the provider is told the new size
 * through the host view's own size reporting when the drag ends and on each stepper tap.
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
    val density = LocalDensity.current.density

    fun settle() {
        if (previewHeightDp != currentHeightDp) onHeightChange(previewHeightDp)
    }
    val onDragStart: () -> Unit = {
        dragBaseDp = previewHeightDp
        dragAccumPx = 0f
    }
    val onDragDelta: (Float) -> Unit = { deltaPx ->
        dragAccumPx += deltaPx
        previewHeightDp = bounds.clamp(dragBaseDp + (dragAccumPx / density).roundToInt())
    }
    val onDragCancel: () -> Unit = { previewHeightDp = bounds.clamp(currentHeightDp) }

    Column(modifier) {
        Box(Modifier.border(Sizes.StrokeThick, MaterialTheme.colorScheme.primary)) {
            Column {
                ResizeHandle(
                    sign = TOP_HANDLE_SIGN,
                    onDragStart = onDragStart,
                    onDragDelta = onDragDelta,
                    onDragEnd = ::settle,
                    onDragCancel = onDragCancel,
                )
                content(previewHeightDp)
                ResizeHandle(
                    sign = BOTTOM_HANDLE_SIGN,
                    onDragStart = onDragStart,
                    onDragDelta = onDragDelta,
                    onDragEnd = ::settle,
                    onDragCancel = onDragCancel,
                )
            }
        }
        ResizeControls(
            previewHeightDp = previewHeightDp,
            bounds = bounds,
            onHeightChange = { next ->
                previewHeightDp = next
                onHeightChange(next)
            },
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
            glyph = stringResource(R.string.widgets_resize_decrease_symbol),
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
            glyph = stringResource(R.string.widgets_resize_increase_symbol),
            enabled = previewHeightDp < bounds.maxDp,
        ) {
            onHeightChange(WidgetHeightResize.step(previewHeightDp, 1, bounds))
        }
        Box(
            modifier = Modifier
                .heightIn(min = Sizes.MinTouchTarget)
                .widthIn(min = Sizes.MinTouchTarget)
                .clickable(role = Role.Button, onClick = onDone)
                .padding(horizontal = Spacing.Small),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.widgets_resize_done),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun ResizeHandle(
    sign: Int,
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
                .fillMaxWidth(HANDLE_BAR_FRACTION)
                .height(Sizes.StrokeThick)
                .background(MaterialTheme.colorScheme.primary),
        )
    }
}

@Composable
private fun StepperButton(label: String, glyph: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .heightIn(min = Sizes.MinTouchTarget)
            .widthIn(min = Sizes.MinTouchTarget)
            .clickable(role = Role.Button, enabled = enabled, onClick = onClick)
            .semantics { contentDescription = label }
            .padding(horizontal = Spacing.Small),
        contentAlignment = Alignment.Center,
    ) {
        // The glyph is a bare minus or plus; the button's name is what TalkBack reads.
        Text(
            text = glyph,
            modifier = Modifier.clearAndSetSemantics {},
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}

private const val TOP_HANDLE_SIGN = -1
private const val BOTTOM_HANDLE_SIGN = 1
private const val HANDLE_BAR_FRACTION = 0.35f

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
