package dev.sebesta.dastlauncher.feature.settings.onboarding.ui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.component.WallpaperSample
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.rememberMorphingIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.icons.AppIcon

private const val COLUMNS = 3
private const val ROWS = 2
private val SampleSize = 64.dp

@Composable
internal fun LookDemo(
    shape: AppIconShape,
    apps: List<AppEntry>,
    description: String,
    modifier: Modifier = Modifier,
) {
    val outline = rememberMorphingIconShape(shape)
    WallpaperSample(modifier.clearAndSetSemantics { contentDescription = description }) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            verticalArrangement = Arrangement.spacedBy(Spacing.ExtraLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            repeat(ROWS) { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.ExtraLarge)) {
                    repeat(COLUMNS) { column -> ShapedIcon(apps.getOrNull(row * COLUMNS + column), outline) }
                }
            }
            WallpaperPalette()
        }
    }
}

@Composable
private fun ShapedIcon(app: AppEntry?, outline: Shape) {
    Box(Modifier.size(SampleSize).clip(outline), contentAlignment = Alignment.Center) {
        if (app == null) {
            Spacer(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.secondaryContainer))
        } else {
            AppIcon(id = app.id, label = app.label, shape = AppIconShape.Square, size = SampleSize)
        }
    }
}

@Composable
private fun WallpaperPalette() {
    val scheme = MaterialTheme.colorScheme
    val colors = listOf(
        scheme.primary,
        scheme.primaryContainer,
        scheme.secondaryContainer,
        scheme.tertiary,
        scheme.tertiaryContainer,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        colors.forEach { Spacer(Modifier.size(Sizes.RowIcon).background(it, CircleShape)) }
    }
}

@Preview
@Composable
private fun LookDemoPreview() {
    DastLauncherTheme { LookDemo(AppIconShape.SoftBurst, emptyList(), "", Modifier.fillMaxSize()) }
}
