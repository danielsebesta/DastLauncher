package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import dev.sebesta.dastlauncher.core.designsystem.shape.roundedCornerShape
import dev.sebesta.dastlauncher.core.designsystem.theme.CornerRadius
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperCardSurface

/**
 * True while this composition sits inside [WallpaperCardSurface], so nested banners skip a second card chrome.
 */
internal val LocalInsideWallpaperCard = compositionLocalOf { false }

/**
 * A prompt inside the content it is about, such as a missing permission in a search category or the missing home
 * role on home. Material 3 has no banner component, so this is a card with two text buttons. TalkBack reads it as
 * one group.
 *
 * @param confirmLabel the action that fixes the situation ("Allow").
 * @param dismissLabel the way out ("Turn off", "Not now").
 * @param backdrop what the banner is drawn on: a surface, or the wallpaper on home, which decides between a filled
 *   surface card and the shared translucent wallpaper card (no outline).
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
    val body: @Composable () -> Unit = {
        InlineBannerBody(
            message = message,
            confirmLabel = confirmLabel,
            onConfirm = onConfirm,
            dismissLabel = dismissLabel,
            onDismiss = onDismiss,
            title = title,
            icon = icon,
        )
    }
    when {
        LocalInsideWallpaperCard.current -> {
            Column(modifier.fillMaxWidth().semantics { isTraversalGroup = true }, content = { body() })
        }

        backdrop == Backdrop.Wallpaper -> {
            WallpaperCardSurface(modifier = modifier.semantics { isTraversalGroup = true }, content = body)
        }

        else -> {
            Card(
                modifier = modifier.fillMaxWidth().semantics { isTraversalGroup = true },
                shape = roundedCornerShape(CornerRadius.SegmentedOuter),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                elevation = CardDefaults.cardElevation(),
            ) {
                body()
            }
        }
    }
}

@Composable
private fun InlineBannerBody(
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    dismissLabel: String,
    onDismiss: () -> Unit,
    title: String?,
    icon: Painter?,
) {
    val contentColor = MaterialTheme.colorScheme.onSurface
    val buttonColors = ButtonDefaults.textButtonColors()
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        // Column so message and actions stack when the host is WallpaperCardSurface (a Box), not only Material Card.
        Column(Modifier.fillMaxWidth()) {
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
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
