package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.AppIconContainer
import dev.sebesta.dastlauncher.core.designsystem.component.AppRow
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.data.search.command.SearchCommand
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

/**
 * A slash command the query named (parity S12): a prompt icon, the command as typed-canonical "/name" and what
 * confirming it does. Tapping asks first; nothing runs from the row itself. [highlighted] marks the best match
 * (rule 31).
 */
@Composable
internal fun CommandResultRow(
    row: SearchRow.Command,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppRow(
        label = stringResource(row.command.titleRes()),
        onClick = onClick,
        icon = { CommandIcon() },
        modifier = modifier.highlightedIf(highlighted),
        preview = { CommandDescription(row.command) },
        backdrop = Backdrop.Surface,
        contentPadding = SearchLayout.RowContentPadding,
        trailing = if (highlighted) ({ BestMatchMark() }) else null,
    )
}

@Composable
private fun CommandIcon() {
    AppIconContainer {
        Box(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.search_ic_command),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Composable
private fun CommandDescription(command: SearchCommand) {
    Text(
        text = stringResource(command.descriptionRes()),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Preview(widthDp = 360)
@Composable
private fun CommandResultRowPreview() {
    SearchPreviewTheme {
        CommandResultRow(
            row = SearchRow.Command(SearchCommand.OpenSettings),
            highlighted = true,
            onClick = {},
        )
    }
}
