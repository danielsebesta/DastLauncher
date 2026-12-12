package dev.sebesta.dastlauncher.feature.home.ui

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
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.WorkApps
import dev.sebesta.dastlauncher.feature.home.data.ThumbSide

/**
 * The "Work apps" row after the "#" section: on while work apps run, off while they are paused (app index spec rules
 * 43 and 46). Without the home role the switch is disabled and the row says why.
 *
 * @param onPausedChange called with the state the user asks for.
 */
@Composable
internal fun WorkAppsRow(
    workApps: WorkApps,
    thumbSide: ThumbSide,
    alpha: () -> Float,
    onPausedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val onThumbRight = thumbSide == ThumbSide.Right
    val running = !workApps.isPaused
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = HomeTokens.RowMinHeight)
            .graphicsLayer { this.alpha = alpha() }
            .toggleable(
                value = running,
                enabled = workApps.canPause,
                role = Role.Switch,
                onValueChange = { onPausedChange(!it) },
            )
            .padding(horizontal = HomeTokens.RowHorizontalPadding, vertical = HomeTokens.RowVerticalPadding),
        horizontalArrangement = if (onThumbRight) Arrangement.Absolute.Right else Arrangement.Absolute.Left,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val switch: @Composable () -> Unit = {
            Switch(checked = running, onCheckedChange = null, enabled = workApps.canPause)
        }
        if (!onThumbRight) switch()
        WorkAppsText(workApps.canPause, onThumbRight, Modifier.weight(1f, fill = false))
        if (onThumbRight) switch()
    }
}

@Composable
private fun WorkAppsText(canPause: Boolean, onThumbRight: Boolean, modifier: Modifier = Modifier) {
    val textAlign = if (onThumbRight) TextAlign.Right else TextAlign.Left
    Column(modifier, horizontalAlignment = if (onThumbRight) Alignment.End else Alignment.Start) {
        Text(
            text = stringResource(R.string.home_work_apps_title),
            style = MaterialTheme.typography.titleLarge,
            color = onWallpaper(),
            textAlign = textAlign,
        )
        if (!canPause) {
            Text(
                text = stringResource(R.string.home_work_apps_needs_home_app),
                style = MaterialTheme.typography.bodyMedium,
                color = onWallpaperVariant(),
                textAlign = textAlign,
            )
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun WorkAppsRowPreview() {
    DastLauncherTheme {
        WorkAppsRow(WorkApps(isPaused = false, canPause = true), ThumbSide.Right, alpha = { 1f }, onPausedChange = {})
    }
}

@Preview(widthDp = 360)
@Composable
private fun WorkAppsRowNeedsHomeAppPreview() {
    DastLauncherTheme {
        WorkAppsRow(WorkApps(isPaused = true, canPause = false), ThumbSide.Left, alpha = { 1f }, onPausedChange = {})
    }
}
