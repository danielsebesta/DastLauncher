package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.AppIconContainer
import dev.sebesta.dastlauncher.core.designsystem.component.AppRow
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.ProfileBadge
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.search.Availability
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewData
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme
import dev.sebesta.dastlauncher.core.designsystem.R as DesignSystemR

/** An app found by search. [highlighted] marks the best match: a tonal container and the Enter key (rule 31). */
@Composable
internal fun AppResultRow(
    row: SearchRow.App,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tags = listOfNotNull(
        when (row.availability) {
            Availability.Available -> null
            Availability.Suspended -> stringResource(R.string.search_tag_suspended)
            Availability.Paused -> stringResource(R.string.search_tag_paused)
        },
    )
    AppRow(
        label = row.label,
        onClick = onClick,
        icon = { AppIcon(row) },
        modifier = modifier.highlightedIf(highlighted),
        profileLabel = row.profile.label(),
        statusTags = tags,
        dimmed = row.availability != Availability.Available,
        backdrop = Backdrop.Surface,
        trailing = if (highlighted) ({ BestMatchMark() }) else null,
    )
}

@Composable
private fun ProfileKind.label(): String? = when (this) {
    ProfileKind.Personal -> null
    ProfileKind.Work, ProfileKind.Clone -> stringResource(R.string.search_profile_work)
    ProfileKind.Private -> stringResource(R.string.search_profile_private)
}

/** Stands in for the app icon until the icon loader lands. */
@Composable
private fun AppIcon(row: SearchRow.App) {
    AppIconContainer(shape = AppIconShape.Circle, badge = row.profile.badge()) {
        Box(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.tertiaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = row.label.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
        }
    }
}

private fun ProfileKind.badge(): (@Composable () -> Unit)? = when (this) {
    ProfileKind.Personal -> null

    ProfileKind.Work, ProfileKind.Clone -> {
        { ProfileBadge(painter = painterResource(DesignSystemR.drawable.designsystem_ic_work)) }
    }

    ProfileKind.Private -> {
        { ProfileBadge(painter = painterResource(R.drawable.search_ic_private)) }
    }
}

/** The tonal container of the best match, as home draws its highlighted row (rule 31). */
@Composable
internal fun Modifier.highlightedIf(highlighted: Boolean): Modifier =
    if (highlighted) background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.large) else this

@Preview(widthDp = 360)
@Composable
private fun AppResultRowPreview() {
    SearchPreviewTheme {
        AppResultRow(row = SearchPreviewData.maps, highlighted = true, onClick = {})
    }
}

@Preview(widthDp = 360)
@Composable
private fun PausedWorkAppResultRowPreview() {
    SearchPreviewTheme {
        AppResultRow(row = SearchPreviewData.mail, highlighted = false, onClick = {})
    }
}
