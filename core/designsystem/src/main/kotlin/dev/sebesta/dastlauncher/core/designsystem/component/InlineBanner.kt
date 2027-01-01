package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import dev.sebesta.dastlauncher.core.designsystem.shape.roundedCornerShape
import dev.sebesta.dastlauncher.core.designsystem.theme.CornerRadius
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperCardSurface

internal val LocalInsideWallpaperCard = compositionLocalOf { false }

@Composable
fun InlineBanner(
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    dismissLabel: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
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
) {
    val contentColor = MaterialTheme.colorScheme.onSurface
    val buttonColors = ButtonDefaults.textButtonColors()
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Column(Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(start = Spacing.Large, top = Spacing.Large, end = Spacing.Large),
                verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
            ) {
                if (title != null) Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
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
