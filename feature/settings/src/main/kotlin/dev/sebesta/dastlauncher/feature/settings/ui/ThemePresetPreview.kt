package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.ProvideAppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.AccentPreset
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.theme.colorFromArgb
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperDim
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.ui.AppIcon
import dev.sebesta.dastlauncher.data.settings.AccentSource
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.ThemePreset
import dev.sebesta.dastlauncher.feature.settings.R

private const val PERCENT = 100f
private const val PREVIEW_APP_ROWS = 3
private const val RAIL_LETTERS = 3
private const val SELECTED_RAIL_LETTER = 2

/**
 * The miniature home a theme card shows: the preset's own scheme, font and icon shape, its wallpaper dim, a clock,
 * three app rows and the rail. It is a picture, not a control, so it carries no semantics of its own.
 */
@Composable
internal fun ThemePresetPreview(
    appearance: AppearanceSettings,
    modifier: Modifier = Modifier,
) {
    val seed = appearance.accent.previewSeed()
    val wallpaper = WallpaperHint(
        colors = listOf(seed),
        supportsDarkText = seed.luminance() > 0.5f,
    )
    DastLauncherTheme(
        themeMode = appearance.theme,
        useSystemFont = appearance.useSystemFont,
        fontSize = appearance.fontSize,
        colorSource = ColorSource.Seed(seed),
        wallpaper = wallpaper,
    ) {
        ProvideAppIconShape(appearance.iconShape) {
            WallpaperDim(dim = appearance.homeDimPercent / PERCENT, modifier = modifier) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(MaterialTheme.shapes.medium)
                        .background(seed),
                ) {
                    MiniHome(appearance)
                }
            }
        }
    }
}

@Composable
private fun MiniHome(appearance: AppearanceSettings) {
    val apps = stringResource(R.string.settings_themes_preview_apps).lines()
    val railLetters = stringResource(R.string.settings_themes_preview_rail)
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(Spacing.Small),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Spacing.Small),
        ) {
            Column {
                Text(
                    text = stringResource(R.string.settings_themes_preview_time),
                    style = DastTheme.onWallpaperColors.shadowed(MaterialTheme.typography.headlineMedium),
                    color = DastTheme.onWallpaperColors.onWallpaper,
                    maxLines = 1,
                )
                Text(
                    text = stringResource(R.string.settings_themes_preview_date),
                    style = MaterialTheme.typography.bodySmall,
                    color = DastTheme.onWallpaperColors.onWallpaperVariant,
                    maxLines = 1,
                )
            }
            apps.take(PREVIEW_APP_ROWS).forEach { app -> PreviewAppRow(app, appearance.iconShape) }
        }
        PreviewRail(railLetters)
    }
}

@Composable
private fun PreviewAppRow(label: String, shape: AppIconShape) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(DastTheme.wallpaperCardContainerColor)
            .padding(horizontal = Spacing.Small, vertical = Spacing.ExtraSmall),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(label = label, shape = shape, size = Sizes.AppIconSmall, showLetter = true)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PreviewRail(letters: String) {
    val shown = letters.take(RAIL_LETTERS)
    val selected = SELECTED_RAIL_LETTER.coerceAtMost(shown.lastIndex)
    Column(
        modifier = Modifier
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(vertical = Spacing.ExtraSmall),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
    ) {
        shown.forEachIndexed { index, letter ->
            Text(
                text = letter.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = if (index == selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}

internal fun AccentSource.previewSeed(): Color = when (this) {
    AccentSource.Wallpaper -> DefaultSeedColor
    is AccentSource.Preset -> AccentPreset.named(name)?.seed ?: DefaultSeedColor
    is AccentSource.Custom -> colorFromArgb(argb)
}

@Preview(widthDp = 320, heightDp = 220)
@Composable
private fun ThemePresetPreviewPreview() {
    DastLauncherTheme {
        ThemePresetPreview(
            appearance = ThemePreset.Sunset.appearance,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
        )
    }
}
