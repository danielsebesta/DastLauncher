package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

private const val MAX_LINES = 2
private const val MAX_LINES_LARGE_FONT = 4
private const val LARGE_FONT_SCALE = 1.5f

private val ItemPadding = PaddingValues(horizontal = Spacing.Large / 2, vertical = Spacing.Medium / 2)

@Composable
internal fun GlanceItem(
    text: String,
    tap: GlanceTap,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    description: String? = null,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
) {
    GlanceItem(tap = tap, modifier = modifier, icon = icon, description = description) {
        Text(
            text = text,
            modifier = if (description != null) Modifier.clearAndSetSemantics {} else Modifier,
            style = DastTheme.onWallpaperColors.shadowed(style),
            color = DastTheme.onWallpaperColors.onWallpaperVariant,
            maxLines = if (LocalDensity.current.fontScale >= LARGE_FONT_SCALE) MAX_LINES_LARGE_FONT else MAX_LINES,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun GlanceItem(
    tap: GlanceTap,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    description: String? = null,
    content: @Composable () -> Unit = {},
) {
    val lineHeight = with(LocalDensity.current) { MaterialTheme.typography.bodyLarge.lineHeight.toDp() }
    Row(
        modifier = modifier
            .opens(tap)
            .semantics { if (description != null) contentDescription = description }
            .padding(ItemPadding)
            .defaultMinSize(minHeight = lineHeight),
        horizontalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = DastTheme.onWallpaperColors.onWallpaperVariant,
                modifier = Modifier.size(iconSize()),
            )
        }
        content()
    }
}

@Composable
private fun iconSize(): Dp = with(LocalDensity.current) { Sizes.GlanceIcon.value.sp.toDp() }

@Preview
@Composable
private fun GlanceItemPreview() {
    DastLauncherTheme {
        GlanceItem(
            text = "07:00",
            tap = glanceTap(label = null, onClick = {}, onLongClick = {}),
            icon = rememberVectorPainter(Icons.Outlined.Alarm),
        )
    }
}
