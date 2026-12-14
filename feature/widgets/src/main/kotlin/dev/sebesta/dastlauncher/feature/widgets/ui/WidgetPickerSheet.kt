package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.SectionHeader
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.feature.widgets.R
import dev.sebesta.dastlauncher.feature.widgets.WidgetPickerState
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetPickerListEntry
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetPickerListModel
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetPreview
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetProviderGroup
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetProviderItem
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetSizeHint
import dev.sebesta.dastlauncher.feature.widgets.picker.widgetPickerListModel
import kotlinx.coroutines.launch

/**
 * Installed widgets grouped by app under letter section headers, with a search field, live previews, and a
 * letter rail. The modal sheet is still experimental in Material 3, so the opt-in lives here.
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
        WidgetPickerContent(
            state = state,
            onQueryChange = onQueryChange,
            loadPreview = loadPreview,
            onSelect = onSelect,
            modifier = Modifier.navigationBarsPadding(),
        )
    }
}

/**
 * Sheet body without the modal chrome: used by the live sheet and by screenshot / UI tests.
 */
@Composable
internal fun WidgetPickerContent(
    state: WidgetPickerState,
    onQueryChange: (String) -> Unit,
    loadPreview: suspend (ProviderSelection) -> WidgetPreview,
    onSelect: (ProviderSelection) -> Unit,
    modifier: Modifier = Modifier,
) {
    val model = remember(state.groups) { widgetPickerListModel(state.groups) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var selectedLetter by remember(model.letters) { mutableIntStateOf(0) }
    val searching = state.query.isNotBlank()

    Column(modifier.padding(horizontal = Spacing.Large)) {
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
        val showRail = !searching && model.letters.isNotEmpty()
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(max = WidgetTokens.PreviewHeight * 5)
                .padding(top = Spacing.Small),
        ) {
            PickerList(
                model = model,
                listState = listState,
                loadPreview = loadPreview,
                onSelect = onSelect,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .then(if (showRail) Modifier.padding(end = Sizes.MinTouchTarget) else Modifier),
            )
            if (showRail) {
                WidgetPickerRail(
                    letters = model.letters,
                    selectedIndex = selectedLetter.coerceIn(0, model.letters.lastIndex),
                    onJump = { index ->
                        selectedLetter = index
                        val letter = model.letters[index]
                        val target = model.firstIndexFor(letter) ?: return@WidgetPickerRail
                        scope.launch { listState.scrollToItem(target) }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight(),
                )
            }
        }
    }
}

@Composable
private fun PickerList(
    model: WidgetPickerListModel,
    listState: LazyListState,
    loadPreview: suspend (ProviderSelection) -> WidgetPreview,
    onSelect: (ProviderSelection) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (model.entries.isEmpty()) {
        Text(
            text = stringResource(R.string.widgets_picker_empty),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(vertical = Spacing.Large),
        )
        return
    }
    val symbolsDescription = stringResource(R.string.widgets_picker_rail_symbols)
    LazyColumn(
        state = listState,
        modifier = modifier.testTag(WidgetPickerTestTags.LIST),
    ) {
        itemsIndexed(
            items = model.entries,
            key = { index, entry -> entryKey(index, entry) },
        ) { _, entry ->
            when (entry) {
                is WidgetPickerListEntry.LetterHeader -> SectionHeader(
                    text = entry.letter,
                    backdrop = Backdrop.Surface,
                    contentDescription = if (entry.letter == AppSection.OTHER) symbolsDescription else null,
                    contentPadding = PaddingValues(),
                )

                is WidgetPickerListEntry.AppHeader -> GroupHeader(entry.group)

                is WidgetPickerListEntry.Provider -> ProviderRow(entry.item, loadPreview, onSelect)
            }
        }
    }
}

private fun entryKey(index: Int, entry: WidgetPickerListEntry): String = when (entry) {
    is WidgetPickerListEntry.LetterHeader -> "letter:${entry.letter}"

    is WidgetPickerListEntry.AppHeader ->
        "app:${entry.group.packageName}:${entry.group.profile}:$index"

    is WidgetPickerListEntry.Provider ->
        "provider:${entry.group.profile}:${entry.item.selection.info.provider.flattenToString()}"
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
        modifier = Modifier.padding(top = Spacing.Medium, bottom = Spacing.Small).semantics { heading() },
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
        WidgetPickerContent(
            state = WidgetPickerState(),
            onQueryChange = {},
            loadPreview = { WidgetPreview.None },
            onSelect = {},
        )
    }
}
