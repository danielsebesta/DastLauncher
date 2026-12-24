package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.DastBottomSheet
import dev.sebesta.dastlauncher.core.designsystem.component.EmptyState
import dev.sebesta.dastlauncher.core.designsystem.component.FilledSearchFieldDefaults
import dev.sebesta.dastlauncher.core.designsystem.component.SectionHeader
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.feature.home.HomeSection
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.pickableApps

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddFavouritesSheet(
    sections: List<HomeSection>,
    favourites: List<AppEntry>,
    onToggle: (AppEntry, Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    DastBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        AddFavouritesContent(sections, favourites, onToggle)
    }
}

@Composable
internal fun AddFavouritesContent(
    sections: List<HomeSection>,
    favourites: List<AppEntry>,
    onToggle: (AppEntry, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val shown = remember(sections, query) { sections.pickableApps(query) }
    val chosen = remember(favourites) { favourites.mapTo(HashSet()) { it.id } }
    Column(modifier.fillMaxHeight()) {
        PickerHeading(query, onQueryChange = { query = it })
        if (shown.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.home_add_favourites_no_match),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                backdrop = Backdrop.Surface,
            )
            return@Column
        }
        LazyColumn(
            modifier = Modifier.weight(1f).testTag(HomeTestTags.ADD_FAVOURITES),
            contentPadding = WindowInsets.navigationBars.asPaddingValues(),
        ) {
            shown.forEach { section ->
                item(key = "section:${section.label}", contentType = "section") {
                    SectionHeader(
                        text = section.label,
                        backdrop = Backdrop.Surface,
                        contentPadding = PaddingValues(horizontal = Spacing.Large),
                    )
                }
                items(section.apps, key = { rowId(it.id) }, contentType = { "app" }) { app ->
                    PickableRow(app, chosen = app.id in chosen, onToggle = { onToggle(app, it) })
                }
            }
        }
    }
}

@Composable
private fun PickerHeading(query: String, onQueryChange: (String) -> Unit) {
    Column(
        modifier = Modifier.padding(start = Spacing.Large, end = Spacing.Large, bottom = Spacing.Small),
        verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        Text(
            text = stringResource(R.string.home_add_favourites_title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
        TextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text(stringResource(R.string.home_add_favourites_search)) },
            leadingIcon = { Icon(imageVector = Icons.Outlined.Search, contentDescription = null) },
            shape = FilledSearchFieldDefaults.shape,
            colors = FilledSearchFieldDefaults.colors(),
        )
    }
}

@Composable
private fun PickableRow(app: AppEntry, chosen: Boolean, onToggle: (Boolean) -> Unit) {
    val profile = rememberAppRowStates(app).profileLabel
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.Small)
            .clip(MaterialTheme.shapes.medium)
            .toggleable(value = chosen, role = Role.Checkbox, onValueChange = onToggle)
            .heightIn(min = Sizes.AppRowMinHeight)
            .padding(horizontal = Spacing.Small, vertical = Spacing.Small),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(id = app.id, label = app.label, size = Sizes.AppIconSmall)
        Column(Modifier.weight(1f)) {
            Text(
                text = app.label,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            profile?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Checkbox(checked = chosen, onCheckedChange = null)
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun AddFavouritesContentPreview() {
    DastLauncherTheme {
        AddFavouritesContent(PreviewData.homeSections, PreviewData.favourites, onToggle = { _, _ -> })
    }
}
