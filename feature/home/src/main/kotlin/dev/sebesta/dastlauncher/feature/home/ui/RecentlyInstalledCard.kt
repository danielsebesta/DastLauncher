package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperCardSurface
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.PreviewData

/**
 * The card above the favourites listing the apps installed most recently (app index spec rules 38–40, parity row
 * L4). It draws on the wallpaper with the shared translucent card surface.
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
    WallpaperCardSurface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.Small)
            .semantics { isTraversalGroup = true },
    ) {
        Column(
            modifier = Modifier.padding(Spacing.Large),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
        ) {
            Text(
                text = stringResource(R.string.home_recently_installed_title),
                style = MaterialTheme.typography.titleMedium,
            )
            apps.forEach { app ->
                RecentlyInstalledRow(app, onOpen, onAddToFavourites, onDismiss)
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
) {
    val openLabel = stringResource(R.string.home_app_action_open)
    val favouriteLabel = stringResource(R.string.home_recently_installed_add_favourite)
    val dismissLabel = stringResource(R.string.home_recently_installed_dismiss)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction(openLabel) {
                        onOpen(app)
                        true
                    },
                    CustomAccessibilityAction(favouriteLabel) {
                        onAddToFavourites(app)
                        true
                    },
                    CustomAccessibilityAction(dismissLabel) {
                        onDismiss(app)
                        true
                    },
                )
            }
            .clickable(onClickLabel = openLabel) { onOpen(app) },
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(id = app.id, label = app.label, size = Sizes.AppIconLarge)
        Text(
            text = app.label,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
        )
        IconButton(
            onClick = { onAddToFavourites(app) },
            modifier = Modifier.size(Sizes.MinTouchTarget),
        ) {
            Icon(
                imageVector = Icons.Outlined.StarBorder,
                contentDescription = favouriteLabel,
            )
        }
        IconButton(
            onClick = { onDismiss(app) },
            modifier = Modifier.size(Sizes.MinTouchTarget),
        ) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = dismissLabel,
            )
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
