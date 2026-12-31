package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.ui.launch.IconPlace
import dev.sebesta.dastlauncher.core.ui.launch.launchIcon
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.RECENTLY_OPENED_MAX
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.preview.PreviewSearchConditions
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewData
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

private const val LARGE_TEXT_APPS = 4
private const val LARGE_TEXT_PLACES = 2

@Composable
internal fun RecentlyOpenedRow(
    apps: List<SearchRow.App>,
    onOpen: (SearchRow.App) -> Unit,
    onOptions: (SearchRow.App) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasLargeText = LocalDensity.current.fontScale >= SearchLayout.LARGE_FONT_SCALE
    val places = if (hasLargeText) LARGE_TEXT_PLACES else RECENTLY_OPENED_MAX
    val shown = if (hasLargeText) apps.take(LARGE_TEXT_APPS) else apps
    Column(modifier) {
        shown.chunked(places).forEach { line ->
            Row(Modifier.fillMaxWidth()) {
                line.forEach { app ->
                    RecentAppTile(app, onOpen = { onOpen(app) }, onOptions = { onOptions(app) }, Modifier.weight(1f))
                }
                repeat(places - line.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun RecentAppTile(
    app: SearchRow.App,
    onOpen: () -> Unit,
    onOptions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val profile = app.profile.label()
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .combinedClickable(
                role = Role.Button,
                onLongClickLabel = stringResource(R.string.search_app_options),
                onLongClick = onOptions,
                onClick = onOpen,
            )
            .semantics { profile?.let { stateDescription = it } }
            .padding(vertical = Spacing.Small),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
    ) {
        AppIcon(
            id = app.appId,
            label = app.label,
            modifier = Modifier.launchIcon(app.appId, IconPlace.Search),
            badge = app.profile.badge(),
        )
        Text(
            text = app.label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = if (app.label.any(Char::isWhitespace)) 2 else 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@PreviewSearchConditions
@Composable
private fun RecentlyOpenedRowPreview() {
    SearchPreviewTheme {
        RecentlyOpenedRow(apps = SearchPreviewData.recentlyOpenedApps, onOpen = {}, onOptions = {})
    }
}
