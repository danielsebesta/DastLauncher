package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.AppIconContainer
import dev.sebesta.dastlauncher.core.designsystem.component.AppRow
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.SectionHeader
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.rail.SETTINGS_RAIL_KEY

/**
 * A synthetic settings row that looks like a normal app row (icon tile + label). It is assembled only in home,
 * never in the app index, and stays reachable whatever the settings say (settings spec rule 13). The terminal
 * Settings section uses the short "Settings" / "Nastavení" label, which also matches the rail; the "DastLauncher"
 * section at the end of the list uses the longer [R.string.home_dastlauncher_settings_row] label so the two rows
 * stay distinct, while search keeps the same longer name so hits stay distinct among other results.
 */
@Composable
internal fun SettingsEntryRow(
    alpha: () -> Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    labelRes: Int = R.string.home_settings_row,
    thumbSide: ThumbSide = ThumbSide.Right,
) {
    val bleed = RowPlateBleed.of(thumbSide, LocalLayoutDirection.current)
    val label = stringResource(labelRes)
    val iconColor = MaterialTheme.colorScheme.onSurface
    AppRow(
        label = label,
        onClick = onClick,
        icon = {
            AppIconContainer(
                shape = AppIconShape.Circle,
                size = Sizes.HomeRowIcon,
                plate = true,
            ) {
                Canvas(Modifier.fillMaxSize()) {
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
        modifier = modifier.rowPlateBleed(bleed).graphicsLayer { this.alpha = alpha() },
        backdrop = Backdrop.Wallpaper,
        onClickLabel = label,
        minHeight = Sizes.HomeRowMinHeight,
        contentPadding = bleed.contentPadding(vertical = HomeTokens.RowVerticalPadding),
    )
}

private const val SETTINGS_ICON_GEAR_SHARE = 0.55f

/**
 * Terminal Settings section after the letter sections and after "#": a plain Settings heading (Niagara-style; not
 * the favourites' no-heading precedent) and one gear-icon row. The rail entry index is favourites + sections.
 */
internal fun LazyListScope.settingsSection(
    sectionCount: Int,
    onOpenSettings: () -> Unit,
    mask: ColumnMask,
    horizontalPadding: PaddingValues = PaddingValues(),
    thumbSide: ThumbSide = ThumbSide.Right,
) {
    val settingsEntry = sectionCount + 1
    val alpha = { mask.alphaOf(rowEntry = settingsEntry) }
    item(key = "section:$SETTINGS_RAIL_KEY", contentType = "section-header") {
        val label = stringResource(R.string.home_settings_row)
        Box(Modifier.padding(horizontalPadding)) {
            SectionHeader(
                text = label,
                modifier = Modifier.graphicsLayer { this.alpha = alpha() },
                contentDescription = label,
                contentPadding = PaddingValues(),
                minHeight = HomeTokens.SectionHeaderHeight,
            )
        }
    }
    item(key = SETTINGS_RAIL_KEY, contentType = "settings-row") {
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
