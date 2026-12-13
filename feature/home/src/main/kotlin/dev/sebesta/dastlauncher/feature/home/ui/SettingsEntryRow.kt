package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.onWallpaperScrim
import dev.sebesta.dastlauncher.feature.home.R

/**
 * The end of the app list: the one row that is not an app. It stays reachable whatever the settings say, because it
 * is a route back into settings (settings spec rule 13).
 */
@Composable
internal fun SettingsEntryRow(alpha: () -> Float, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.HomeRowMinHeight)
            .graphicsLayer { this.alpha = alpha() }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = HomeTokens.RowVerticalPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.home_settings_row),
            style = MaterialTheme.typography.titleLarge,
            color = DastTheme.onWallpaperColors.onWallpaperVariant,
            textAlign = TextAlign.Start,
            modifier = Modifier.onWallpaperScrim(),
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun SettingsEntryRowPreview() {
    DastLauncherTheme {
        SettingsEntryRow(alpha = { 1f }, onClick = {})
    }
}
