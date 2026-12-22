package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme

@Composable
internal fun SheetOptionRow(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    summary: String? = null,
    opensSubmenu: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    SettingsNavigationRow(
        title = label,
        onClick = onClick,
        summary = summary,
        icon = rememberVectorPainter(icon),
        showChevron = opensSubmenu,
        trailingContent = trailing,
    )
}

@Preview
@Composable
private fun SheetOptionRowPreview() {
    DastLauncherTheme {
        SheetOptionRow(label = "Change icon", icon = Icons.Outlined.Palette, onClick = {}, opensSubmenu = true)
    }
}
