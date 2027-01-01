package dev.sebesta.dastlauncher.core.ui.modes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.DastLoadingIndicator
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.MonochromeLook
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.onWallpaperScrim
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.ui.AppIcon
import dev.sebesta.dastlauncher.core.ui.R

@Composable
fun ModePreviewButton(
    mode: LauncherMode,
    source: @Composable () -> ModePreviewSource?,
    onActivate: (String) -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable (AppEntry) -> Unit = { AppIcon(it.label, showLetter = true) },
) {
    var open by remember(mode.id) { mutableStateOf(false) }
    val title = stringResource(R.string.ui_mode_preview, mode.name)
    IconButton(onClick = { open = true }, modifier = modifier.size(Sizes.MinTouchTarget)) {
        Icon(Icons.Outlined.Visibility, contentDescription = title)
    }
    if (!open) return
    val apps = source()
    AlertDialog(
        onDismissRequest = { open = false },
        title = { Text(title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        text = {
            if (apps == null) {
                DastLoadingIndicator(stringResource(R.string.ui_mode_loading))
            } else {
                ModePreviewContent(mode, apps, icon)
            }
        },
        confirmButton = {
            Button(
                enabled = apps != null,
                onClick = {
                    open = false
                    onActivate(mode.id)
                },
            ) {
                Text(stringResource(R.string.ui_mode_activate))
            }
        },
        dismissButton = {
            TextButton(onClick = { open = false }) { Text(stringResource(R.string.ui_mode_back)) }
        },
    )
}

@Composable
private fun ModePreviewContent(
    mode: LauncherMode,
    source: ModePreviewSource,
    icon: @Composable (AppEntry) -> Unit,
) {
    val rows = remember(source, mode) { source.rows(mode) }
    MonochromeLook(mode.monochrome) {
        ModePreviewBackdrop(mode.background, source.dimPercent) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = Spacing.Large, vertical = Spacing.Medium),
            ) {
                if (rows.favourites.isNotEmpty()) {
                    item { PreviewHeading(stringResource(R.string.ui_mode_favourites)) }
                    items(rows.favourites) { app -> PreviewRow(app, source.showLabels, icon) }
                }
                if (rows.apps.isEmpty()) {
                    item { PreviewHeading(stringResource(R.string.ui_mode_empty)) }
                } else {
                    item { PreviewHeading(stringResource(R.string.ui_mode_apps)) }
                    items(rows.apps) { app -> PreviewRow(app, true, icon) }
                }
            }
        }
    }
}

@Composable
private fun PreviewHeading(label: String) {
    val colors = DastTheme.onWallpaperColors
    Text(
        label,
        modifier = Modifier.padding(vertical = Spacing.Small).semantics { heading() }.onWallpaperScrim(),
        color = colors.onWallpaper,
        style = colors.shadowed(MaterialTheme.typography.labelLarge),
    )
}

@Composable
private fun PreviewRow(app: AppEntry, showLabel: Boolean, icon: @Composable (AppEntry) -> Unit) {
    val colors = DastTheme.onWallpaperColors
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = DastTheme.listDensity.rowMinHeight)
            .semantics(mergeDescendants = true) { if (!showLabel) contentDescription = app.label },
        horizontalArrangement = Arrangement.spacedBy(Spacing.Large),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon(app)
        if (showLabel) {
            Text(
                text = app.label,
                modifier = Modifier.onWallpaperScrim(),
                color = colors.onWallpaper,
                style = colors.shadowed(MaterialTheme.typography.titleMedium),
            )
        }
    }
}

@Preview(widthDp = 320, heightDp = 480)
@Composable
private fun ModePreviewContentPreview() {
    val app = AppEntry(AppEntryId("mail", "Mail", 0), "Mail", ProfileKind.Personal, "M")
    DastLauncherTheme {
        ModePreviewContent(LauncherMode("work", "Work"), ModePreviewSource(listOf(app), emptyList(), true, 0)) {
            AppIcon(it.label, showLetter = true)
        }
    }
}
