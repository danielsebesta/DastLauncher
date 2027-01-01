package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.feature.home.R

internal fun rowTrailing(
    reorderable: Boolean,
    id: String,
    openNotifications: (() -> Unit)?,
    onRemove: () -> Unit,
): (@Composable () -> Unit)? =
    when {
        reorderable -> reorderHandle(shown = true, key = id, onRemove = onRemove)
        openNotifications != null -> ({ NotificationDetailButton(openNotifications) })
        else -> null
    }

@Composable
private fun NotificationDetailButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = stringResource(R.string.home_app_action_row_popup),
            tint = DastTheme.onWallpaperColors.onWallpaper,
        )
    }
}
