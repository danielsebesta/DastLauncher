package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.feature.widgets.R
import dev.sebesta.dastlauncher.feature.widgets.WidgetPickerState
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetPreview
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetProviderGroup
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetProviderItem
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetSizeHint

/**
 * The installed widgets, one group per app, with a search field and a preview for each. The modal sheet is still
 * experimental in Material 3, so the opt-in lives here, as in the home app sheet.
 *
 * @param loadPreview blocking work done off the main thread by the caller; called once per visible row.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WidgetPickerSheet(
    state: WidgetPickerState,
    onQueryChange: (String) -> Unit,
    loadPreview: suspend (ProviderSelection) -> WidgetPreview,
    onSelect: (ProviderSelection) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(Modifier.navigationBarsPadding().padding(horizontal = Spacing.Large)) {
            Text(
                text = stringResource(R.string.widgets_picker_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = Spacing.Small).semantics { heading() },
            )
            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text(stringResource(R.string.widgets_picker_search)) },
            )
            PickerList(state.groups, loadPreview, onSelect)
        }
    }
}

@Composable
private fun PickerList(
    groups: List<WidgetProviderGroup>,
    loadPreview: suspend (ProviderSelection) -> WidgetPreview,
    onSelect: (ProviderSelection) -> Unit,
) {
    if (groups.isEmpty()) {
        Text(
            text = stringResource(R.string.widgets_picker_empty),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(vertical = Spacing.Large),
        )
        return
    }
    LazyColumn(Modifier.heightIn(max = WidgetTokens.PreviewHeight * 5)) {
        groups.forEach { group ->
            item(key = "app:${group.packageName}:${group.profile}") { GroupHeader(group) }
            items(group.providers, key = { "${group.profile}:${it.selection.info.provider.flattenToString()}" }) {
                ProviderRow(it, loadPreview, onSelect)
            }
        }
    }
}

@Composable
private fun GroupHeader(group: WidgetProviderGroup) {
    Text(
        text = if (group.profileKind == WidgetProfileKind.Work) {
            stringResource(R.string.widgets_picker_group_work, group.appLabel)
        } else {
            group.appLabel
        },
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = Spacing.Large, bottom = Spacing.Small).semantics { heading() },
    )
}

@Composable
private fun ProviderRow(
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
            .clickable(role = Role.Button) { onSelect(item.selection) }
            .padding(vertical = Spacing.Small),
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

@Preview
@Composable
private fun WidgetPickerSheetPreview() {
    DastLauncherTheme {
        WidgetPickerSheet(WidgetPickerState(), onQueryChange = {
        }, loadPreview = { WidgetPreview.None }, onSelect = {}, onDismiss = {})
    }
}
