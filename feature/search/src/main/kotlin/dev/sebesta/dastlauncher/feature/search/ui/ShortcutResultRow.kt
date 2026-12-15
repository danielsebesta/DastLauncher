package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.AppRow
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

/**
 * An app shortcut found by its label: the shortcut's own icon, the label and the app that owns it. Tapping starts the
 * shortcut (section 2.2). [highlighted] marks the best match (rule 31).
 */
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
        icon = { InitialIcon(row.label) },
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
