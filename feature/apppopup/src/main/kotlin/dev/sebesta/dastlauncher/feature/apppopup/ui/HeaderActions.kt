package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetTokens
import dev.sebesta.dastlauncher.feature.apppopup.R

/** The round App info and Uninstall buttons beside the app name; Uninstall is a soft tonal error container. */
@Composable
internal fun HeaderActions(onAppInfo: () -> Unit, onUninstall: (() -> Unit)?) {
    Row(horizontalArrangement = Arrangement.spacedBy(AppSheetTokens.HeaderActionGap)) {
        HeaderIconButton(
            onClick = onAppInfo,
            icon = Icons.Filled.Info,
            description = stringResource(R.string.apppopup_app_info),
            container = MaterialTheme.colorScheme.surfaceContainerHighest,
            content = MaterialTheme.colorScheme.onSurface,
        )
        if (onUninstall != null) {
            HeaderIconButton(
                onClick = onUninstall,
                icon = Icons.Filled.Delete,
                description = stringResource(R.string.apppopup_uninstall),
                container = MaterialTheme.colorScheme.errorContainer.copy(
                    alpha = AppSheetTokens.UNINSTALL_CONTAINER_ALPHA,
                ),
                content = MaterialTheme.colorScheme.onErrorContainer,
            )
        }
    }
}

@Composable
private fun HeaderIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    description: String,
    container: Color,
    content: Color,
) {
    FilledTonalIconButton(
        onClick = onClick,
        modifier = Modifier.size(AppSheetTokens.HeaderAction),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = container,
            contentColor = content,
        ),
    ) {
        Icon(imageVector = icon, contentDescription = description)
    }
}

@Preview
@Composable
private fun HeaderActionsPreview() {
    DastLauncherTheme {
        HeaderActions(onAppInfo = {}, onUninstall = {})
    }
}
