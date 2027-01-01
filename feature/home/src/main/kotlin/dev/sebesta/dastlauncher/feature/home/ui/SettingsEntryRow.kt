package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.AppIconContainer
import dev.sebesta.dastlauncher.core.designsystem.component.AppRow
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.rail.drawGearGlyph
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.rail.SETTINGS_RAIL_KEY

@Composable
internal fun SettingsEntryRow(
    alpha: () -> Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    thumbSide: ThumbSide = ThumbSide.Right,
) {
    val bleed = RowPlateBleed.of(thumbSide, LocalLayoutDirection.current)
    val label = stringResource(R.string.home_settings_row)
    val bare = DastTheme.monochrome
    val colors = MaterialTheme.colorScheme
    val iconColor = if (bare) DastTheme.onWallpaperColors.onWallpaper else colors.onSecondaryContainer
    val plateColor = if (bare) Color.Transparent else colors.secondaryContainer
    AppRow(
        label = label,
        onClick = onClick,
        icon = {
            AppIconContainer(
                size = DastTheme.listDensity.iconSize,
            ) {
                Canvas(Modifier.fillMaxSize().background(plateColor)) {
                    drawGearGlyph(
                        center = Offset(size.width / 2f, size.height / 2f),
                        size = size.minDimension * SETTINGS_ICON_GEAR_SHARE,
                        color = iconColor,
                        alpha = 1f,
                        filled = true,
                    )
                }
            }
        },
        modifier = modifier.rowPlateBleed(bleed).fadesWith(alpha),
        backdrop = Backdrop.Wallpaper,
        onClickLabel = label,
        minHeight = DastTheme.listDensity.rowMinHeight,
        contentPadding = bleed.contentPadding(vertical = HomeTokens.RowVerticalPadding),
    )
}

private const val SETTINGS_ICON_GEAR_SHARE = 0.62f

internal fun LazyGridScope.settingsSection(
    sectionCount: Int,
    onOpenSettings: () -> Unit,
    mask: ColumnMask,
    horizontalPadding: PaddingValues = PaddingValues(),
    thumbSide: ThumbSide = ThumbSide.Right,
) {
    val settingsEntry = sectionCount + 1
    val alpha = mask.alphaLambda(rowEntry = settingsEntry)
    item(key = "section:$SETTINGS_RAIL_KEY", span = FullHomeRow, contentType = "section-gap") {
        Spacer(Modifier.height(HomeTokens.ListGap))
    }
    item(key = SETTINGS_RAIL_KEY, span = FullHomeRow, contentType = "settings-row") {
        Box(Modifier.padding(horizontalPadding)) {
            SettingsEntryRow(alpha, onOpenSettings, thumbSide = thumbSide)
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun SettingsEntryRowPreview() {
    DastLauncherTheme {
        SettingsEntryRow(alpha = { 1f }, onClick = {})
    }
}
