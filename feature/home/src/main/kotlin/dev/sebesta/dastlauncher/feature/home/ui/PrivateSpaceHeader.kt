package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.onWallpaperScrim
import dev.sebesta.dastlauncher.feature.home.R

/**
 * The first row of the private space at the end of the list, after the work row: "Private space", a lock glyph,
 * and Lock or Unlock (app index spec rule 49). While locked this is all that shows. While unlocked it also offers
 * Install apps, Settings on Android 16+, and collapsing the apps under it (rule 52).
 *
 * @param onLockChange called with the state the user asks for: true locks, false unlocks.
 * @param expanded whether the apps under the header are shown. The section opens expanded after each unlock.
 */
@Composable
internal fun PrivateSpaceHeader(
    isLocked: Boolean,
    alpha: () -> Float,
    onLockChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = true,
    offersSettings: Boolean = false,
    onExpandedChange: (Boolean) -> Unit = {},
    onInstallApps: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
) {
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<androidx.compose.ui.unit.IntSize>()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.HomeRowMinHeight)
            .graphicsLayer { this.alpha = alpha() }
            .padding(vertical = HomeTokens.RowVerticalPadding),
    ) {
        PrivateSpaceTitleRow(isLocked, expanded, onLockChange, onExpandedChange)
        AnimatedVisibility(
            visible = !isLocked,
            enter = fadeIn(effects) + expandVertically(spatial),
            exit = fadeOut(effects) + shrinkVertically(spatial),
            label = "private space actions",
        ) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(HomeTokens.TagGap)) {
                TextButton(onClick = onInstallApps) {
                    Text(stringResource(R.string.home_private_install))
                }
                if (offersSettings) {
                    TextButton(onClick = onOpenSettings, modifier = Modifier.testTag(HomeTestTags.PRIVATE_SETTINGS)) {
                        Text(stringResource(R.string.home_private_settings))
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivateSpaceTitleRow(
    isLocked: Boolean,
    expanded: Boolean,
    onLockChange: (Boolean) -> Unit,
    onExpandedChange: (Boolean) -> Unit,
) {
    val wallpaper = DastTheme.onWallpaperColors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.Lock,
            contentDescription = null,
            tint = wallpaper.onWallpaper,
            modifier = Modifier.size(Sizes.RowIcon).onWallpaperScrim(),
        )
        Text(
            text = stringResource(R.string.home_private_title),
            // The title sits bare on the wallpaper; only the glyph plates keep a scrim of their own.
            style = wallpaper.shadowed(MaterialTheme.typography.titleLarge),
            color = wallpaper.onWallpaper,
            textAlign = TextAlign.Start,
            modifier = Modifier
                .weight(1f)
                .padding(start = HomeTokens.IconLabelGap)
                .semantics { heading() },
        )
        if (!isLocked) {
            IconButton(
                onClick = { onExpandedChange(!expanded) },
                modifier = Modifier.size(Sizes.MinTouchTarget),
            ) {
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = stringResource(
                        if (expanded) R.string.home_private_collapse else R.string.home_private_expand,
                    ),
                    tint = wallpaper.onWallpaper,
                    modifier = Modifier.onWallpaperScrim(),
                )
            }
        }
        TextButton(onClick = { onLockChange(!isLocked) }) {
            Text(stringResource(if (isLocked) R.string.home_private_unlock else R.string.home_private_lock))
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun PrivateSpaceHeaderLockedPreview() {
    DastLauncherTheme {
        PrivateSpaceHeader(isLocked = true, alpha = { 1f }, onLockChange = {})
    }
}

@Preview(widthDp = 360)
@Composable
private fun PrivateSpaceHeaderUnlockedPreview() {
    DastLauncherTheme {
        PrivateSpaceHeader(
            isLocked = false,
            alpha = { 1f },
            onLockChange = {},
            offersSettings = true,
            onInstallApps = {},
            onOpenSettings = {},
        )
    }
}
