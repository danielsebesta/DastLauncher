package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.ui.AppIcon
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.PreviewData

/**
 * The card above the favourites listing the apps installed most recently (app index spec rules 38–40, parity row
 * L4). It draws on the wallpaper, which home is, so it uses the on-wallpaper roles, like the not-home card.
 *
 * @param apps the newest installs, newest first; the caller decides the window and what was dismissed.
 * @param onOpen opens [AppEntry].
 * @param onAddToFavourites adds [AppEntry] to the favourites.
 * @param onDismiss dismisses this install of [AppEntry] from the card, for good.
 */
@Composable
internal fun RecentlyInstalledCard(
    apps: List<AppEntry>,
    onOpen: (AppEntry) -> Unit,
    onAddToFavourites: (AppEntry) -> Unit,
    onDismiss: (AppEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (apps.isEmpty()) return
    val contentColor = DastTheme.onWallpaperColors.onWallpaper
    val buttonColors = ButtonDefaults.textButtonColors(contentColor = contentColor)
    OutlinedCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Small)
            .semantics { isTraversalGroup = true },
        border = BorderStroke(Sizes.Stroke, contentColor),
        colors = CardDefaults.outlinedCardColors(containerColor = DastTheme.onWallpaperColors.scrim),
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Column(
                modifier = Modifier.padding(Spacing.Large),
                verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
            ) {
                Text(
                    text = stringResource(R.string.home_recently_installed_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                apps.forEach { app ->
                    RecentlyInstalledRow(app, onOpen, onAddToFavourites, onDismiss, buttonColors)
                }
            }
        }
    }
}

@Composable
private fun RecentlyInstalledRow(
    app: AppEntry,
    onOpen: (AppEntry) -> Unit,
    onAddToFavourites: (AppEntry) -> Unit,
    onDismiss: (AppEntry) -> Unit,
    buttonColors: ButtonColors,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIcon(id = app.id, label = app.label, size = HomeTokens.AppIconSize)
            Text(
                text = app.label,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.Small, Alignment.End),
            modifier = Modifier.fillMaxWidth(),
        ) {
            TextButton(onClick = { onDismiss(app) }, colors = buttonColors) {
                Text(text = stringResource(R.string.home_recently_installed_dismiss))
            }
            TextButton(onClick = { onAddToFavourites(app) }, colors = buttonColors) {
                Text(text = stringResource(R.string.home_recently_installed_add_favourite))
            }
            TextButton(onClick = { onOpen(app) }, colors = buttonColors) {
                Text(text = stringResource(R.string.home_app_action_open))
            }
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun RecentlyInstalledCardPreview() {
    val now = 1_700_000_000_000L
    val apps = listOf("Camera", "Maps").map { label ->
        PreviewData.entry(label, label.first().toString()).copy(firstInstallTimeMillis = now)
    }
    DastLauncherTheme {
        RecentlyInstalledCard(apps = apps, onOpen = {}, onAddToFavourites = {}, onDismiss = {})
    }
}
