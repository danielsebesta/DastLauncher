package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import dev.sebesta.dastlauncher.core.designsystem.illustration.Illustration
import dev.sebesta.dastlauncher.core.designsystem.illustration.IllustrationImage
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.onWallpaperScrim

@Composable
fun EmptyState(
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    icon: Painter? = null,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
    backdrop: Backdrop = Backdrop.Wallpaper,
    secondaryActionLabel: String? = null,
    onSecondaryAction: () -> Unit = {},
    announce: Boolean = false,
    illustration: Illustration? = null,
) {
    val (titleColor, messageColor) = emptyStateColors(backdrop)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (announce) {
                    Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                } else {
                    Modifier
                },
            )
            .padding(Spacing.ExtraLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        Column(
            modifier = if (backdrop == Backdrop.Wallpaper) {
                Modifier.onWallpaperScrim(MaterialTheme.shapes.medium).padding(Spacing.Medium)
            } else {
                Modifier
            },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.Small),
        ) {
            if (illustration != null) IllustrationImage(illustration, Modifier.size(Sizes.Illustration))
            if (icon != null) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    modifier = Modifier.size(Sizes.EmptyStateIcon),
                    tint = messageColor,
                )
            }
            Text(
                text = title,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleMedium,
                color = titleColor,
                textAlign = TextAlign.Center,
            )
            if (message != null) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = messageColor,
                    textAlign = TextAlign.Center,
                )
            }
        }
        EmptyStateActions(actionLabel, onAction, secondaryActionLabel, onSecondaryAction)
    }
}

@Composable
private fun EmptyStateActions(
    actionLabel: String?,
    onAction: () -> Unit,
    secondaryActionLabel: String?,
    onSecondaryAction: () -> Unit,
) {
    if (actionLabel == null && secondaryActionLabel == null) return
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        if (actionLabel != null) {
            FilledTonalButton(
                onClick = onAction,
                modifier = Modifier.heightIn(min = Sizes.MinTouchTarget),
            ) { Text(text = actionLabel) }
        }
        if (secondaryActionLabel != null) {
            TextButton(
                onClick = onSecondaryAction,
                modifier = Modifier.heightIn(min = Sizes.MinTouchTarget),
            ) { Text(text = secondaryActionLabel) }
        }
    }
}

@Composable
private fun emptyStateColors(backdrop: Backdrop): Pair<Color, Color> = when (backdrop) {
    Backdrop.Wallpaper -> DastTheme.onWallpaperColors.let { it.onWallpaper to it.onWallpaperVariant }
    Backdrop.Surface -> MaterialTheme.colorScheme.let { it.onSurface to it.onSurfaceVariant }
}
