package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.theme.glanceClockAutoSize
import dev.sebesta.dastlauncher.core.designsystem.theme.glanceClockTextStyle
import dev.sebesta.dastlauncher.feature.glance.clock.quietMarker

@Composable
internal fun DefaultClock(
    clock: String,
    action: GlanceTapAction,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Text(
        text = quietMarker(clock),
        modifier = modifier
            .opens(glanceTap(tapActionLabel(action), onClick, onLongClick))
            .padding(start = Spacing.Small, top = Spacing.ExtraSmall, end = Spacing.Small)
            .defaultMinSize(minHeight = Sizes.MinTouchTarget),
        style = DastTheme.onWallpaperColors.shadowed(glanceClockTextStyle()),
        color = DastTheme.onWallpaperColors.onWallpaper,
        maxLines = 1,
        autoSize = glanceClockAutoSize(),
    )
}

@Preview
@Composable
private fun DefaultClockPreview() {
    DastLauncherTheme { DefaultClock("14:30", GlanceTapAction.ClockDefault, onClick = {}, onLongClick = {}) }
}
