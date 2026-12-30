package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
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

private val ItemPadding = PaddingValues(
    start = Spacing.Small,
    top = Spacing.ExtraSmall / 2,
    end = Spacing.ExtraSmall,
    bottom = Spacing.ExtraSmall / 2,
)

@Composable
internal fun GlanceItem(
    text: String,
    tap: GlanceTap,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    ending: String? = null,
    description: String? = null,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
) {
    val shadowed = DastTheme.onWallpaperColors.shadowed(style)
    GlanceItem(tap = tap, modifier = modifier, icon = icon, description = description) {
        val silentWhenDescribed = if (description != null) Modifier.clearAndSetSemantics {} else Modifier
        if (ending != null) {
            GlanceEndingText(title = text, ending = ending, style = shadowed, modifier = silentWhenDescribed)
        } else {
            Text(
                text = text,
                modifier = silentWhenDescribed,
                style = shadowed,
                color = DastTheme.onWallpaperColors.onWallpaperVariant,
                maxLines = GLANCE_MAX_LINES,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun GlanceItem(
    tap: GlanceTap,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    description: String? = null,
    content: @Composable RowScope.() -> Unit = {},
) {
    val lineHeight = with(LocalDensity.current) { MaterialTheme.typography.bodyLarge.lineHeight.toDp() }
    Row(
        modifier = modifier
            .opens(tap)
            .semantics { if (description != null) contentDescription = description }
            .padding(ItemPadding)
            .defaultMinSize(minHeight = lineHeight),
        horizontalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
        verticalAlignment = Alignment.Top,
    ) {
        if (icon != null) {
            Box(modifier = Modifier.height(lineHeight), contentAlignment = Alignment.Center) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    tint = DastTheme.onWallpaperColors.onWallpaperVariant,
                    modifier = Modifier.size(iconSize()),
                )
            }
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
