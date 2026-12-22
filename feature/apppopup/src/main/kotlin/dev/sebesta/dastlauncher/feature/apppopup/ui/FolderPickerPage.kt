package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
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
        for (folder in folders) {
            FolderChoice(folder = folder, onMembership = { member -> onMembership(folder.id, member) })
        }
        PopupRow(
            label = stringResource(R.string.apppopup_new_folder),
            click = RowClick(onClick = onNewFolder),
            leading = { Icon(Icons.Filled.Add, contentDescription = null) },
        )
    }
}

@Composable
private fun FolderChoice(
    folder: FolderSummary,
    onMembership: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.MinTouchTarget)
            .clip(MaterialTheme.shapes.large)
            .toggleable(value = folder.containsTarget, role = Role.Checkbox, onValueChange = onMembership)
            .padding(horizontal = Spacing.Large),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = folder.name,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
        )
        Checkbox(checked = folder.containsTarget, onCheckedChange = null)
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
