package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.AppRow
import dev.sebesta.dastlauncher.core.designsystem.component.WallpaperSample
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.ListDensity
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.ProvideScrimContentColors
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperDim
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.data.settings.SummaryTime
import dev.sebesta.dastlauncher.feature.glance.summary.digest.rememberSummaryTimeLabel

internal const val WALLPAPER_DIM_SAMPLE_TAG = "wallpaperDimSample"

@Composable
internal fun WallpaperDimSample(
    dim: Float,
    modifier: Modifier = Modifier,
    apps: List<AppEntry> = emptyList(),
    density: ListDensity = ListDensity.Normal,
) {
    ProvideScrimContentColors(onScrim = true) {
        WallpaperSample(modifier.clearAndSetSemantics { testTag = WALLPAPER_DIM_SAMPLE_TAG }) {
            WallpaperDim(dim = dim, modifier = Modifier.fillMaxWidth()) {
                if (apps.isEmpty()) HomeSketch(density) else SampleRows(apps, density)
            }
        }
    }
}

@Composable
private fun SampleRows(apps: List<AppEntry>, density: ListDensity) {
    Column(Modifier.fillMaxWidth().padding(vertical = Spacing.Small)) {
        apps.forEach { app ->
            AppRow(
                label = app.label,
                onClick = null,
                icon = { AppIcon(id = app.id, label = app.label, size = density.iconSize) },
                minHeight = density.rowMinHeight,
            )
        }
    }
}

@Composable
private fun HomeSketch(density: ListDensity) {
    val colors = DastTheme.onWallpaperColors
    Column(
        modifier = Modifier.fillMaxWidth().padding(Spacing.Large),
        verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
    ) {
        Text(
            text = rememberSummaryTimeLabel(SampleTime),
            color = colors.onWallpaper,
            style = colors.shadowed(MaterialTheme.typography.displaySmall),
            maxLines = 1,
        )
        LabelShares.forEach { share -> SketchedRow(share, density) }
    }
}

@Composable
private fun SketchedRow(labelShare: Float, density: ListDensity) {
    Row(
        modifier = Modifier.heightIn(min = density.rowMinHeight),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Large),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(
            Modifier.size(density.iconSize).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
        )
        Spacer(
            Modifier
                .fillMaxWidth(labelShare)
                .height(Spacing.Medium)
                .background(DastTheme.onWallpaperColors.onWallpaperVariant, CircleShape),
        )
    }
}

private val SampleTime = SummaryTime(hour = 9, minute = 30)
private val LabelShares = listOf(0.45f, 0.6f)

@Preview(widthDp = 360)
@Composable
private fun WallpaperDimSamplePreview() {
    DastLauncherTheme { WallpaperDimSample(dim = 0.3f, modifier = Modifier.fillMaxWidth()) }
}
