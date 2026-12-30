package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSliderRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.ListDensity
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.feature.settings.R

@Composable
internal fun WallpaperDimSetting(
    percent: Int,
    onCommit: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    apps: List<AppEntry> = emptyList(),
    density: ListDensity = ListDensity.Normal,
) {
    var shownPercent by remember(percent) { mutableIntStateOf(percent) }
    Column(modifier) {
        WallpaperDimSample(
            dim = shownPercent / PERCENT,
            apps = apps,
            density = density,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = Spacing.Large, top = Spacing.Large, end = Spacing.Large),
        )
        SettingsSliderRow(
            title = stringResource(R.string.settings_wallpaper_dim_title),
            value = percent,
            valueRange = 0..AppearanceSettings.MAX_HOME_DIM_PERCENT,
            step = AppearanceSettings.HOME_DIM_STEP_PERCENT,
            valueLabel = { stringResource(R.string.settings_wallpaper_dim_value, it) },
            onValueChange = { shownPercent = it },
            onValueChangeFinished = onCommit,
            enabled = enabled,
        )
    }
}

private const val PERCENT = 100f

@Preview(widthDp = 360)
@Composable
private fun WallpaperDimSettingPreview() {
    DastLauncherTheme { WallpaperDimSetting(percent = 30, onCommit = {}) }
}
