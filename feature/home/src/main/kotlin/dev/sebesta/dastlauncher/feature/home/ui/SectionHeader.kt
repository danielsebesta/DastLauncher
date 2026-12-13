package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.onWallpaperScrim
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.R

/** The letter above a section, left-aligned with the rows; announced as a heading so heading navigation works. */
@Composable
internal fun SectionHeader(
    key: String,
    alpha: () -> Float,
    modifier: Modifier = Modifier,
) {
    val description = if (key == AppSection.OTHER) {
        stringResource(R.string.home_rail_symbols)
    } else {
        stringResource(R.string.home_section_heading, key)
    }
    val wallpaperColors = DastTheme.onWallpaperColors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.HomeRowMinHeight / 2)
            .graphicsLayer { this.alpha = alpha() }
            .semantics {
                heading()
                contentDescription = description
            },
        contentAlignment = Alignment.TopStart,
    ) {
        Text(
            text = key,
            style = wallpaperColors.shadowed(MaterialTheme.typography.titleMedium),
            color = wallpaperColors.onWallpaperVariant,
            textAlign = TextAlign.Start,
            modifier = Modifier.onWallpaperScrim(),
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun SectionHeaderPreview() {
    DastLauncherTheme {
        SectionHeader(key = "C", alpha = { 1f })
    }
}

@Preview(widthDp = 360)
@Composable
private fun SectionHeaderSymbolsPreview() {
    DastLauncherTheme {
        SectionHeader(key = AppSection.OTHER, alpha = { 1f })
    }
}
