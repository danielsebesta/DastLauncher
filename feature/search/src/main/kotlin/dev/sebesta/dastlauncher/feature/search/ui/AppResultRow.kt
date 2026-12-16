package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.AppRow
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.ProfileBadge
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.data.icons.PreviewAppIconLoader
import dev.sebesta.dastlauncher.data.icons.ProvideAppIconLoader
import dev.sebesta.dastlauncher.data.search.Availability
import dev.sebesta.dastlauncher.data.search.HiddenLevel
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
    onLongClick: () -> Unit = {},
) {
    // A suspended app is spoken as "Paused" (home design brief, section 11), like a paused work app.
    val suspended = row.availability == Availability.Suspended
    val tags = listOfNotNull(
        when (row.availability) {
            Availability.Available -> null
            Availability.Suspended, Availability.Paused -> stringResource(R.string.search_tag_paused)
        },
        if (row.hidden != HiddenLevel.Everywhere) stringResource(R.string.search_tag_hidden) else null,
    )
    AppRow(
        label = row.label,
        onClick = onClick,
        onLongClick = onLongClick,
        onLongClickLabel = stringResource(R.string.search_app_options),
        icon = {
            AppIcon(
                id = row.appId,
                label = row.label,
                badge = row.profile.badge(),
                desaturated = suspended,
            )
        },
        modifier = modifier.highlightedIf(highlighted),
        profileLabel = row.profile.label(),
        statusTags = tags,
        dimmed = row.availability == Availability.Paused,
        suspended = suspended,
        backdrop = Backdrop.Surface,
        contentPadding = SearchLayout.RowContentPadding,
        trailing = if (highlighted) ({ BestMatchMark() }) else null,
    )
}

@Composable
private fun ProfileKind.label(): String? = when (this) {
    ProfileKind.Personal -> null
    ProfileKind.Work, ProfileKind.Clone -> stringResource(R.string.search_profile_work)
    ProfileKind.Private -> stringResource(R.string.search_profile_private)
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

/**
 * The tonal container of the best match (rule 31): a pill inside the list's 16 dp margins, never edge to edge. The
 * extra-large corner rounds a one-line row to a stadium and keeps a taller, wrapped row a rounded rectangle.
 */
@Composable
internal fun Modifier.highlightedIf(highlighted: Boolean): Modifier =
    if (highlighted) background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.extraLarge) else this

@Preview(widthDp = 360)
@Composable
private fun AppResultRowPreview() {
    SearchPreviewTheme {
        AppResultRow(row = SearchPreviewData.maps, highlighted = true, onClick = {})
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppResultRowWithIconPreview() {
    SearchPreviewTheme {
        ProvideAppIconLoader(PreviewAppIconLoader(LocalContext.current)) {
            AppResultRow(row = SearchPreviewData.maps, highlighted = false, onClick = {})
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun PausedWorkAppResultRowPreview() {
    SearchPreviewTheme {
        AppResultRow(row = SearchPreviewData.mail, highlighted = false, onClick = {})
    }
}

@Preview(widthDp = 360)
@Composable
private fun SuspendedAppResultRowPreview() {
    SearchPreviewTheme {
        AppResultRow(row = SearchPreviewData.frozen, highlighted = false, onClick = {})
    }
}

@Preview(widthDp = 360)
@Composable
private fun HiddenAppResultRowPreview() {
    SearchPreviewTheme {
        AppResultRow(row = SearchPreviewData.hiddenNotes, highlighted = false, onClick = {})
    }
}
