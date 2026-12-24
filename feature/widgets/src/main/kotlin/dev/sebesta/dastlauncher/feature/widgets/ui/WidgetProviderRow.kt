package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.widgets.R
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetPreview
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetProviderItem
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetSizeHint

@Composable
internal fun WidgetProviderRow(
    item: WidgetProviderItem,
    loadPreview: suspend (ProviderSelection) -> WidgetPreview,
    onSelect: (ProviderSelection) -> Unit,
    fallback: @Composable () -> Unit,
) {
    val currentLoad by rememberUpdatedState(loadPreview)
    val preview by produceState<WidgetPreview?>(null, item.selection) {
        value = currentLoad(item.selection)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.Small)
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(role = Role.Button) { onSelect(item.selection) }
            .padding(Spacing.Medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        Box(
            Modifier.fillMaxWidth().height(WidgetTokens.PreviewHeight),
            contentAlignment = Alignment.Center,
        ) {
            preview?.let { PreviewContent(it, item, fallback) }
        }
        Column {
            Text(text = item.selection.label, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = sizeText(item.sizeHint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PreviewContent(preview: WidgetPreview, item: WidgetProviderItem, fallback: @Composable () -> Unit) {
    var failed by remember(preview) { mutableStateOf(false) }
    when {
        failed || preview is WidgetPreview.None -> fallback()

        preview is WidgetPreview.Live -> LiveWidgetPreview(
            preview = preview,
            naturalSize = naturalSize(item.sizeHint, item.selection.heightDp),
            onFail = { failed = true },
        )

        preview is WidgetPreview.Image -> Image(
            bitmap = preview.bitmap.asImageBitmap(),
            contentDescription = stringResource(R.string.widgets_picker_preview, item.selection.label),
            contentScale = ContentScale.Fit,
        )
    }
}

internal fun naturalSize(hint: WidgetSizeHint, heightDp: Int): DpSize {
    val width = when (hint) {
        is WidgetSizeHint.Cells -> WidgetTokens.CellWidth * hint.columns
        is WidgetSizeHint.Dp -> hint.width.dp
    }
    return DpSize(
        width = if (width > 0.dp) width.coerceAtMost(LargestPreviewSide) else WidgetTokens.CellWidth,
        height = heightDp.dp.coerceAtMost(LargestPreviewSide),
    )
}

@Composable
private fun sizeText(hint: WidgetSizeHint): String = when (hint) {
    is WidgetSizeHint.Cells -> stringResource(R.string.widgets_picker_size_cells, hint.columns, hint.rows)
    is WidgetSizeHint.Dp -> stringResource(R.string.widgets_picker_size_dp, hint.width, hint.height)
}

private val LargestPreviewSide = 960.dp
