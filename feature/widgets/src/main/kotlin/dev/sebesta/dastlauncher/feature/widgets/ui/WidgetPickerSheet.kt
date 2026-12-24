package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.AppIconContainer
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.DastBottomSheet
import dev.sebesta.dastlauncher.core.designsystem.component.EmptyState
import dev.sebesta.dastlauncher.core.designsystem.component.FilledSearchFieldDefaults
import dev.sebesta.dastlauncher.core.designsystem.component.SectionHeader
import dev.sebesta.dastlauncher.core.designsystem.component.SheetTitle
import dev.sebesta.dastlauncher.core.designsystem.illustration.Illustration
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.rail.RailLayout
import dev.sebesta.dastlauncher.core.ui.rail.RailSetup
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.feature.widgets.R
import dev.sebesta.dastlauncher.feature.widgets.WidgetPickerState
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetPickerListEntry
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetPickerListModel
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetPreview
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetProviderGroup
import dev.sebesta.dastlauncher.feature.widgets.picker.pickerGroupKey
import dev.sebesta.dastlauncher.feature.widgets.picker.suggestWidgetGroups
import dev.sebesta.dastlauncher.feature.widgets.picker.widgetPickerListModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WidgetPickerSheet(
    state: WidgetPickerState,
    onQueryChange: (String) -> Unit,
    onToggleGroup: (String) -> Unit,
    loadPreview: suspend (ProviderSelection) -> WidgetPreview,
    onSelect: (ProviderSelection) -> Unit,
    onDismiss: () -> Unit,
    railSetup: RailSetup? = null,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    DastBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        WidgetPickerContent(
            state = state,
            onQueryChange = onQueryChange,
            onToggleGroup = onToggleGroup,
            loadPreview = loadPreview,
            onSelect = onSelect,
            railSetup = railSetup,
            topInWindow = expandedContentTop(),
        )
    }
}

@Composable
private fun expandedContentTop(): Int = with(LocalDensity.current) {
    WindowInsets.statusBars.getTop(this) +
        WidgetTokens.SheetHandle.roundToPx() + WidgetTokens.SheetHandlePadding.roundToPx() * 2
}

@Composable
internal fun WidgetPickerContent(
    state: WidgetPickerState,
    onQueryChange: (String) -> Unit,
    onToggleGroup: (String) -> Unit,
    loadPreview: suspend (ProviderSelection) -> WidgetPreview,
    onSelect: (ProviderSelection) -> Unit,
    modifier: Modifier = Modifier,
    railSetup: RailSetup? = null,
    topInWindow: Int = 0,
) {
    val searching = state.query.isNotBlank()
    val expandedKeys = remember(state.groups, state.expandedGroupKey, searching) {
        if (searching) state.groups.map { it.pickerGroupKey() }.toSet() else setOfNotNull(state.expandedGroupKey)
    }
    val model = rememberListModel(state.groups, expandedKeys, searching)
    val listState = rememberLazyListState()
    val rail = rememberPickerRailState(model, listState, railSetup)
    val shownRail = railSetup.takeIf { !searching && model.letters.isNotEmpty() }
    Box(modifier.fillMaxSize()) {
        Column {
            PickerHeading(
                query = state.query,
                onQueryChange = onQueryChange,
                modifier = Modifier.clearOfRail(railSetup?.layout),
            )
            PickerList(
                model = model,
                expandedKeys = expandedKeys,
                listState = listState,
                loadPreview = loadPreview,
                onToggleGroup = onToggleGroup,
                onSelect = onSelect,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = Spacing.Small)
                    .clearOfRail(shownRail?.layout),
                alphaOf = { index -> rail.alphaOf(rail.sectionOf(index)) },
            )
        }
        if (shownRail != null) {
            WidgetPickerRail(
                letters = model.letters,
                state = rail,
                setup = shownRail,
                topInWindow = topInWindow,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

@Composable
private fun rememberListModel(
    groups: List<WidgetProviderGroup>,
    expandedKeys: Set<String>,
    searching: Boolean,
): WidgetPickerListModel {
    val locale = LocalLocale.current.platformLocale
    return remember(groups, expandedKeys, searching, locale) {
        val suggestions = if (searching) emptyList() else suggestWidgetGroups(groups)
        widgetPickerListModel(groups, suggestions, expandedKeys, locale)
    }
}

@Composable
private fun Modifier.clearOfRail(rail: RailLayout?): Modifier {
    val strip = with(LocalDensity.current) { (rail?.strip?.width ?: 0f).toDp() }
    return absolutePadding(
        left = if (rail?.thumbSide == ThumbSide.Left) strip else Spacing.Large,
        right = if (rail?.thumbSide == ThumbSide.Right) strip else Spacing.Large,
    )
}

@Composable
private fun PickerHeading(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .padding(top = Spacing.Medium)
            .heightIn(max = WidgetTokens.PickerHeadingHeight)
            .verticalScroll(rememberScrollState()),
    ) {
        SheetTitle(
            text = stringResource(R.string.widgets_picker_title),
            modifier = Modifier.padding(bottom = Spacing.Small),
        )
        Text(
            text = stringResource(R.string.widgets_picker_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = Spacing.Small),
        )
        TextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text(stringResource(R.string.widgets_picker_search)) },
            leadingIcon = { Icon(imageVector = Icons.Outlined.Search, contentDescription = null) },
            shape = FilledSearchFieldDefaults.shape,
            colors = FilledSearchFieldDefaults.colors(),
        )
    }
}

@Composable
private fun PickerList(
    model: WidgetPickerListModel,
    expandedKeys: Set<String>,
    listState: LazyListState,
    loadPreview: suspend (ProviderSelection) -> WidgetPreview,
    onToggleGroup: (String) -> Unit,
    onSelect: (ProviderSelection) -> Unit,
    alphaOf: (Int) -> Float,
    modifier: Modifier = Modifier,
) {
    if (model.entries.isEmpty()) {
        EmptyState(
            title = stringResource(R.string.widgets_picker_empty),
            modifier = modifier,
            backdrop = Backdrop.Surface,
            announce = true,
            illustration = Illustration.NothingFound,
        )
        return
    }
    val symbolsDescription = stringResource(R.string.widgets_picker_rail_symbols)
    LazyColumn(
        state = listState,
        modifier = modifier.testTag(WidgetPickerTestTags.LIST),
        contentPadding = WindowInsets.navigationBars.asPaddingValues(),
    ) {
        itemsIndexed(
            items = model.entries,
            key = { _, entry -> entryKey(entry) },
        ) { index, entry ->
            Box(Modifier.graphicsLayer { alpha = alphaOf(index) }) {
                when (entry) {
                    WidgetPickerListEntry.SuggestionsHeader -> SectionHeader(
                        text = stringResource(R.string.widgets_picker_suggestions),
                        backdrop = Backdrop.Surface,
                        contentPadding = PaddingValues(),
                    )

                    is WidgetPickerListEntry.LetterHeader -> SectionHeader(
                        text = entry.letter,
                        backdrop = Backdrop.Surface,
                        contentDescription = if (entry.letter == AppSection.OTHER) symbolsDescription else null,
                        contentPadding = PaddingValues(),
                    )

                    is WidgetPickerListEntry.AppHeader -> AppPickerRow(
                        group = entry.group,
                        expanded = entry.group.pickerGroupKey() in expandedKeys,
                        onToggle = { onToggleGroup(entry.group.pickerGroupKey()) },
                    )

                    is WidgetPickerListEntry.Provider -> WidgetProviderRow(
                        item = entry.item,
                        loadPreview = loadPreview,
                        onSelect = onSelect,
                        fallback = { AppPickerIcon(entry.group) },
                    )
                }
            }
        }
    }
}

private fun entryKey(entry: WidgetPickerListEntry): String = when (entry) {
    WidgetPickerListEntry.SuggestionsHeader -> "suggestions"

    is WidgetPickerListEntry.LetterHeader -> "letter:${entry.letter}"

    is WidgetPickerListEntry.AppHeader ->
        "app:${if (entry.suggested) "s" else "l"}:${entry.group.pickerGroupKey()}"

    is WidgetPickerListEntry.Provider ->
        "provider:${if (entry.suggested) "s" else "l"}:${entry.group.pickerGroupKey()}:" +
            entry.item.selection.info.provider.flattenToString()
}

@Composable
private fun AppPickerRow(
    group: WidgetProviderGroup,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val name = if (group.profileKind == WidgetProfileKind.Work) {
        stringResource(R.string.widgets_picker_group_work, group.appLabel)
    } else {
        group.appLabel
    }
    val count = group.providers.size
    val countLabel = pluralStringResource(R.plurals.widgets_picker_widget_count, count, count)
    val stateLabel = stringResource(
        if (expanded) R.string.widgets_picker_expanded else R.string.widgets_picker_collapsed,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.MinTouchTarget)
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button, onClick = onToggle)
            .semantics(mergeDescendants = true) { stateDescription = stateLabel }
            .padding(vertical = Spacing.Small),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppPickerIcon(group)
        Column(Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = countLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AppPickerIcon(group: WidgetProviderGroup) {
    AppIconContainer {
        val icon = group.icon
        if (icon != null) {
            val bitmap = remember(icon) { icon.asImageBitmap() }
            Image(
                bitmap = bitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            val trimmed = group.appLabel.trim()
            if (trimmed.isNotEmpty()) {
                val letter = String(Character.toChars(trimmed.codePointAt(0)))
                Text(
                    text = letter.uppercase(LocalLocale.current.platformLocale),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.clearAndSetSemantics { },
                )
            }
        }
    }
}

@Preview
@Composable
private fun WidgetPickerSheetPreview() {
    DastLauncherTheme {
        WidgetPickerContent(
            state = WidgetPickerState(),
            onQueryChange = {},
            onToggleGroup = {},
            loadPreview = { WidgetPreview.None },
            onSelect = {},
        )
    }
}
