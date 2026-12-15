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
 * A contact found by name: a monogram, the name and the number that would be dialled. Tapping opens the contact in the
 * contacts app (section 2.2). [highlighted] marks the best match (rule 31).
 */
@Composable
internal fun ContactResultRow(
    row: SearchRow.Contact,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppRow(
        label = row.name,
        onClick = onClick,
        icon = { InitialIcon(row.name) },
        modifier = modifier.highlightedIf(highlighted),
        preview = row.number?.let { number -> { ContactNumber(number) } },
        backdrop = Backdrop.Surface,
        contentPadding = SearchLayout.RowContentPadding,
        trailing = if (highlighted) ({ BestMatchMark() }) else null,
    )
}

@Composable
private fun ContactNumber(number: String) {
    Text(
        text = number,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Preview(widthDp = 360)
@Composable
private fun ContactResultRowPreview() {
    SearchPreviewTheme {
        ContactResultRow(
            row = SearchRow.Contact("content://contacts/1", "Petr Novák", "777 123 456", null),
            highlighted = true,
            onClick = {},
        )
    }
}
