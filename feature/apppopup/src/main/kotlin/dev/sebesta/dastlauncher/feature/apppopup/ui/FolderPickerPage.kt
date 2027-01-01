package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.component.items
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.FolderSummary
import dev.sebesta.dastlauncher.feature.apppopup.R

@Composable
internal fun FolderPickerPage(
    folders: List<FolderSummary>,
    onMembership: (String, Boolean) -> Unit,
    onNewFolder: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        SheetHeader(
            header = HeaderModel(title = stringResource(R.string.apppopup_folder)),
            onClose = onCancel,
        )
        SegmentedCardGroup(
            Modifier.padding(horizontal = Spacing.Large).padding(top = Spacing.Small, bottom = Spacing.Large),
        ) {
            items(folders) { folder ->
                FolderChoice(folder = folder, onMembership = { member -> onMembership(folder.id, member) })
            }
            item {
                SettingsNavigationRow(
                    title = stringResource(R.string.apppopup_new_folder),
                    onClick = onNewFolder,
                    icon = rememberVectorPainter(Icons.Filled.Add),
                )
            }
        }
    }
}

@Composable
private fun FolderChoice(
    folder: FolderSummary,
    onMembership: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    ListItem(
        modifier = modifier.toggleable(
            value = folder.containsTarget,
            role = Role.Checkbox,
            onValueChange = onMembership,
        ),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        trailingContent = { Checkbox(checked = folder.containsTarget, onCheckedChange = null) },
    ) {
        Text(text = folder.name)
    }
}

@Preview
@Composable
private fun FolderPickerPagePreview() {
    DastLauncherTheme {
        FolderPickerPage(
            folders = listOf(FolderSummary(id = "travel", name = "Travel", containsTarget = true)),
            onMembership = { _, _ -> },
            onNewFolder = {},
            onCancel = {},
        )
    }
}
