package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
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
) {
    val currentLoad by rememberUpdatedState(loadPreview)
    val preview by produceState<WidgetPreview>(WidgetPreview.None, item.selection) {
        value = currentLoad(item.selection)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.MinTouchTarget)
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button) { onSelect(item.selection) }
            .padding(start = Spacing.ExtraLarge, top = Spacing.Small, bottom = Spacing.Small),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Large),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PreviewBox(preview, item.selection.label)
        Column(Modifier.weight(1f)) {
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
private fun PreviewBox(preview: WidgetPreview, label: String) {
    val box = Modifier.size(WidgetTokens.PreviewWidth, WidgetTokens.PreviewHeight)
    Box(box, contentAlignment = Alignment.Center) {
        when (preview) {
            is WidgetPreview.Generated -> GeneratedWidgetPreview(preview.views)

            is WidgetPreview.Image -> Image(
                bitmap = preview.bitmap.asImageBitmap(),
                contentDescription = stringResource(R.string.widgets_picker_preview, label),
                contentScale = ContentScale.Fit,
            )

            WidgetPreview.None -> Unit
        }
    }
}

@Composable
private fun sizeText(hint: WidgetSizeHint): String = when (hint) {
    is WidgetSizeHint.Cells -> stringResource(R.string.widgets_picker_size_cells, hint.columns, hint.rows)
    is WidgetSizeHint.Dp -> stringResource(R.string.widgets_picker_size_dp, hint.width, hint.height)
}
