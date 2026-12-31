package dev.sebesta.dastlauncher.feature.settings.modes

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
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
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.feature.settings.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ModeAppsSheet(
    title: String,
    apps: List<ModeAppOption>,
    chosen: List<ModeEntry>,
    onToggle: (ModeEntry, Boolean) -> Unit,
    onDismiss: () -> Unit,
    suggested: List<ModeAppOption> = emptyList(),
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    DastBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        ModeAppsContent(title, apps, chosen, onToggle, suggested = suggested)
    }
}

@Composable
internal fun ModeAppsContent(
    title: String,
    apps: List<ModeAppOption>,
    chosen: List<ModeEntry>,
    onToggle: (ModeEntry, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    suggested: List<ModeAppOption> = emptyList(),
) {
    var query by rememberSaveable { mutableStateOf("") }
    val offered = if (query.isBlank()) suggested else emptyList()
    val shown = remember(apps, query, offered) {
        apps.filter { it.label.contains(query.trim(), ignoreCase = true) } - offered.toSet()
    }
    Column(modifier.fillMaxHeight()) {
        PickerHeading(title, query, onQueryChange = { query = it })
        if (shown.isEmpty() && offered.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.settings_gesture_app_picker_no_match),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                backdrop = Backdrop.Surface,
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = WindowInsets.navigationBars.asPaddingValues(),
            ) {
                if (offered.isNotEmpty()) {
                    item { ModeAppsHeading(R.string.settings_mode_apps_distracting) }
                    modeAppRows(offered, chosen, onToggle)
                    item { ModeAppsHeading(R.string.settings_mode_apps_others) }
                }
                modeAppRows(shown, chosen, onToggle)
            }
        }
    }
}

private fun LazyListScope.modeAppRows(
    apps: List<ModeAppOption>,
    chosen: List<ModeEntry>,
    onToggle: (ModeEntry, Boolean) -> Unit,
) {
    items(apps, key = { "${it.id.packageName}/${it.id.activityName}/${it.id.profileSerial}" }) { app ->
        ModeAppRow(app, chosen = app.entry in chosen, onToggle = { onToggle(app.entry, it) })
    }
}

@Composable
private fun ModeAppsHeading(@StringRes text: Int) {
    SectionHeader(
        text = stringResource(text),
        backdrop = Backdrop.Surface,
        minHeight = Sizes.SectionHeaderCompact,
    )
}

@Composable
private fun PickerHeading(title: String, query: String, onQueryChange: (String) -> Unit) {
    Column(
        modifier = Modifier.padding(start = Spacing.Large, end = Spacing.Large, bottom = Spacing.Small),
        verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
        TextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text(stringResource(R.string.settings_gesture_app_picker_search)) },
            leadingIcon = { Icon(imageVector = Icons.Outlined.Search, contentDescription = null) },
            shape = FilledSearchFieldDefaults.shape,
            colors = FilledSearchFieldDefaults.colors(),
        )
    }
}

@Composable
private fun ModeAppRow(app: ModeAppOption, chosen: Boolean, onToggle: (Boolean) -> Unit) {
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
            if (app.entry.profileKind == ProfileKind.Work) {
                Text(
                    text = stringResource(R.string.settings_mode_app_work),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Checkbox(checked = chosen, onCheckedChange = null)
    }
}

internal val ModeAppsPreviewData = listOf("Calendar", "Mail", "Maps", "Messages", "Photos").map { label ->
    val packageName = "com.example.${label.lowercase()}"
    ModeAppOption(
        id = AppEntryId(packageName, "Main", profileSerial = 0L),
        label = label,
        entry = ModeEntry(packageName, "Main", ProfileKind.Personal),
    )
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun ModeAppsContentPreview() {
    DastLauncherTheme {
        ModeAppsContent(
            title = stringResource(R.string.settings_mode_favourites),
            apps = ModeAppsPreviewData,
            chosen = ModeAppsPreviewData.take(2).map { it.entry },
            onToggle = { _, _ -> },
        )
    }
}
