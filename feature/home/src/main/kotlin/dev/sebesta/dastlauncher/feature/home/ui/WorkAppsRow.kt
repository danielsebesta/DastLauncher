package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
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
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.WorkApps

/**
 * The "Work apps" row after the "#" section: on while work apps run, off while they are paused (app index spec rules
 * 43 and 46). Without the home role the switch is disabled and the row says why.
 *
 * @param onPausedChange called with the state the user asks for.
 */
@Composable
internal fun WorkAppsRow(
    workApps: WorkApps,
    alpha: () -> Float,
    onPausedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val running = !workApps.isPaused
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.HomeRowMinHeight)
            .graphicsLayer { this.alpha = alpha() }
            .toggleable(
                value = running,
                enabled = workApps.canPause,
                role = Role.Switch,
                onValueChange = { onPausedChange(!it) },
            )
            .padding(vertical = HomeTokens.RowVerticalPadding),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val switch: @Composable () -> Unit = {
            Switch(checked = running, onCheckedChange = null, enabled = workApps.canPause)
        }
        switch()
        WorkAppsText(workApps.canPause, Modifier.weight(1f, fill = false).padding(start = HomeTokens.IconLabelGap))
    }
}

@Composable
private fun WorkAppsText(canPause: Boolean, modifier: Modifier = Modifier) {
    val textAlign = TextAlign.Start
    val wallpaperColors = DastTheme.onWallpaperColors
    Column(modifier, horizontalAlignment = Alignment.Start) {
        Text(
            text = stringResource(R.string.home_work_apps_title),
            // Bare on the wallpaper like every other home row: the shadow carries it, not a card.
            style = wallpaperColors.shadowed(MaterialTheme.typography.titleLarge),
            color = wallpaperColors.onWallpaper,
            textAlign = textAlign,
        )
        val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
        val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<androidx.compose.ui.unit.IntSize>()
        AnimatedVisibility(
            visible = !canPause,
            enter = fadeIn(effects) + expandVertically(spatial),
            exit = fadeOut(effects) + shrinkVertically(spatial),
            label = "work apps needs home hint",
        ) {
            Text(
                text = stringResource(R.string.home_work_apps_needs_home_app),
                style = wallpaperColors.shadowed(MaterialTheme.typography.bodyMedium),
                color = wallpaperColors.onWallpaperVariant,
                textAlign = textAlign,
            )
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun WorkAppsRowPreview() {
    DastLauncherTheme {
        WorkAppsRow(WorkApps(isPaused = false, canPause = true), alpha = { 1f }, onPausedChange = {})
    }
}

@Preview(widthDp = 360)
@Composable
private fun WorkAppsRowNeedsHomeAppPreview() {
    DastLauncherTheme {
        WorkAppsRow(WorkApps(isPaused = true, canPause = false), alpha = { 1f }, onPausedChange = {})
    }
}
