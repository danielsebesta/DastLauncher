package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/**
 * A prompt inside the content it is about, such as a missing permission in a search category or the missing home
 * role on home. Material 3 has no banner component, so this is an outlined card with two text buttons. TalkBack
 * reads it as one group.
 *
 * @param confirmLabel the action that fixes the situation ("Allow").
 * @param dismissLabel the way out ("Turn off", "Not now").
 * @param backdrop what the banner is drawn on: a surface, or the wallpaper on home, which decides between the
 *   surface roles and the on-wallpaper ones.
 */
@Composable
fun InlineBanner(
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    dismissLabel: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    icon: Painter? = null,
    backdrop: Backdrop = Backdrop.Surface,
) {
    val contentColor = when (backdrop) {
        Backdrop.Wallpaper -> DastTheme.onWallpaperColors.onWallpaper
        Backdrop.Surface -> MaterialTheme.colorScheme.onSurface
    }
    val containerColor = when (backdrop) {
        Backdrop.Wallpaper -> DastTheme.onWallpaperColors.scrim
        Backdrop.Surface -> CardDefaults.outlinedCardColors().containerColor
    }
    val border = when (backdrop) {
        Backdrop.Wallpaper -> BorderStroke(Sizes.Stroke, DastTheme.onWallpaperColors.onWallpaper)
        Backdrop.Surface -> CardDefaults.outlinedCardBorder()
    }
    // On a surface the buttons keep the theme's accent; on the wallpaper they take the role that reads there.
    val buttonColors = when (backdrop) {
        Backdrop.Wallpaper -> ButtonDefaults.textButtonColors(contentColor = contentColor)
        Backdrop.Surface -> ButtonDefaults.textButtonColors()
    }
    OutlinedCard(
        modifier = modifier.fillMaxWidth().semantics { isTraversalGroup = true },
        border = border,
        colors = CardDefaults.outlinedCardColors(containerColor = containerColor),
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Row(
                modifier = Modifier.padding(start = Spacing.Large, top = Spacing.Large, end = Spacing.Large),
                horizontalArrangement = Arrangement.spacedBy(Spacing.Large),
            ) {
                if (icon != null) {
                    Icon(painter = icon, contentDescription = null, tint = contentColor)
                }
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall)) {
                    if (title != null) Text(text = title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = messageColor(backdrop),
                    )
                }
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(Spacing.Small),
                horizontalArrangement = Arrangement.spacedBy(Spacing.Small, Alignment.End),
            ) {
                TextButton(onClick = onDismiss, colors = buttonColors) {
                    Text(text = dismissLabel)
                }
                TextButton(onClick = onConfirm, colors = buttonColors) {
                    Text(text = confirmLabel)
                }
            }
        }
    }
}

/** The secondary text colour: on the wallpaper the variant role, which the scrim already keeps readable. */
@Composable
private fun messageColor(backdrop: Backdrop): Color = when (backdrop) {
    Backdrop.Wallpaper -> DastTheme.onWallpaperColors.onWallpaperVariant
    Backdrop.Surface -> MaterialTheme.colorScheme.onSurfaceVariant
}
