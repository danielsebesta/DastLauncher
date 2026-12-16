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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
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
        font = appearance.font,
        fontSize = appearance.fontSize,
        colorSource = ColorSource.Seed(seed),
        wallpaper = wallpaper,
    ) {
        // A picture of home, not text to read: kept at font scale 1 so the miniature keeps home's proportions at any
        // system font size instead of overflowing its icons and rows.
        val density = LocalDensity.current
        ProvideAppIconShape(appearance.iconShape) {
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 1f)) {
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
}

@Composable
private fun MiniHome(appearance: AppearanceSettings) {
    val apps = stringResource(R.string.settings_themes_preview_apps).lines()
    val railLetters = stringResource(R.string.settings_themes_preview_rail)
    val ink = DastTheme.onWallpaperColors
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(Spacing.Small),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(start = Spacing.ExtraSmall),
            verticalArrangement = Arrangement.spacedBy(Spacing.Small),
        ) {
            Column {
                Text(
                    text = stringResource(R.string.settings_themes_preview_time),
                    // A miniature of the glance clock, so it takes the clock's emphasised face.
                    style = ink.shadowed(MaterialTheme.typography.headlineSmallEmphasized),
                    color = ink.onWallpaper,
                    maxLines = 1,
                )
                Text(
                    text = stringResource(R.string.settings_themes_preview_date),
                    style = ink.shadowed(MaterialTheme.typography.labelMedium),
                    color = ink.onWallpaperVariant,
                    maxLines = 1,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall)) {
                apps.take(PREVIEW_APP_ROWS).forEach { app -> PreviewAppRow(app, appearance.iconShape) }
            }
        }
        PreviewRail(railLetters)
    }
}

/** A home row in miniature: icon and name straight on the wallpaper, as home draws them, with no card behind. */
@Composable
private fun PreviewAppRow(label: String, shape: AppIconShape) {
    val ink = DastTheme.onWallpaperColors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(label = label, shape = shape, size = Sizes.RowIcon, showLetter = true)
        Text(
            text = label,
            style = ink.shadowed(MaterialTheme.typography.bodyMedium),
            color = ink.onWallpaper,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** The rail in miniature: bare letters on the wallpaper, the touched one in the wallpaper's accent. */
@Composable
private fun PreviewRail(letters: String) {
    val ink = DastTheme.onWallpaperColors
    val shown = letters.take(RAIL_LETTERS)
    val selected = SELECTED_RAIL_LETTER.coerceAtMost(shown.lastIndex)
    Column(
        modifier = Modifier.padding(vertical = Spacing.ExtraSmall),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
    ) {
        shown.forEachIndexed { index, letter ->
            Text(
                text = letter.toString(),
                style = ink.shadowed(MaterialTheme.typography.labelMedium),
                color = if (index == selected) {
                    ink.accents.accent.takeOrElse { ink.onWallpaper }
                } else {
                    ink.onWallpaperVariant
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
