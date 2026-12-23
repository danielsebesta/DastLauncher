package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.AppRow
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.ui.launch.IconPlace
import dev.sebesta.dastlauncher.core.ui.launch.launchIcon
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

@Composable
internal fun ShortcutResultRow(
    row: SearchRow.Shortcut,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppRow(
        label = row.label,
        onClick = onClick,
        icon = { InitialIcon(row.label, Modifier.launchIcon(row.shortcutId, IconPlace.Search)) },
        modifier = modifier.highlightedIf(highlighted),
        preview = { OwningApp(row.appLabel) },
        backdrop = Backdrop.Surface,
        contentPadding = SearchLayout.RowContentPadding,
        trailing = if (highlighted) ({ BestMatchMark() }) else null,
    )
}

@Composable
private fun OwningApp(label: String) {
    Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Preview(widthDp = 360)
@Composable
private fun ShortcutResultRowPreview() {
    SearchPreviewTheme {
        ShortcutResultRow(
            row = SearchRow.Shortcut("0|com.example.mail|compose", "Compose", "Mail", null),
            highlighted = false,
            onClick = {},
        )
    }
}
