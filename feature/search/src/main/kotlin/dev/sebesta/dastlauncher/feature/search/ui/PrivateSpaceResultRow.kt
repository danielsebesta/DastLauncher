package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.AppIconContainer
import dev.sebesta.dastlauncher.core.designsystem.component.AppRow
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.data.search.apps.PrivateSpaceSearchEntry
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

/**
 * The synthetic Private Space row (app index rule 55): a lock in place of an app icon. It stands for no app, so it
 * carries no badge; tapping it unlocks the space or opens its setup. [highlighted] marks the best match (rule 31).
 */
@Composable
internal fun PrivateSpaceResultRow(
    row: SearchRow.PrivateSpace,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppRow(
        label = row.label,
        onClick = onClick,
        icon = { PrivateSpaceIcon() },
        modifier = modifier.highlightedIf(highlighted),
        backdrop = Backdrop.Surface,
        contentPadding = SearchLayout.RowContentPadding,
        trailing = if (highlighted) ({ BestMatchMark() }) else null,
    )
}

@Composable
private fun PrivateSpaceIcon() {
    AppIconContainer {
        Box(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.search_ic_private),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun PrivateSpaceResultRowPreview() {
    SearchPreviewTheme {
        PrivateSpaceResultRow(
            row = SearchRow.PrivateSpace(PrivateSpaceSearchEntry.ID_UNLOCK, "Private space"),
            highlighted = true,
            onClick = {},
        )
    }
}
