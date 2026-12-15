package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.feature.settings.R

/**
 * The font row (parity C8): the title, a live line of text drawn in the current font so the choice is felt
 * before it is picked, and the current font's name at the end. Tapping opens the choice dialog.
 */
@Composable
internal fun FontSettingsRow(
    appearance: AppearanceSettings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    ListItem(
        onClick = onClick,
        modifier = modifier.semantics { role = Role.Button },
        enabled = enabled,
        supportingContent = {
            Text(
                text = stringResource(R.string.settings_font_preview),
                style = MaterialTheme.typography.bodyLarge,
            )
        },
        trailingContent = {
            Text(
                text = currentFontLabel(appearance),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        verticalAlignment = Alignment.CenterVertically,
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        shapes = ListItemDefaults.shapes(
            shape = RectangleShape,
            selectedShape = RectangleShape,
            pressedShape = RectangleShape,
            focusedShape = RectangleShape,
            hoveredShape = RectangleShape,
            draggedShape = RectangleShape,
        ),
    ) {
        Text(text = stringResource(R.string.settings_font_title))
    }
}

@Composable
private fun currentFontLabel(appearance: AppearanceSettings): String {
    val custom = appearance.customFont
    return when {
        custom != null -> custom.displayName ?: stringResource(R.string.settings_font_custom_fallback)

        else -> when (appearance.font) {
            LauncherFont.PlusJakartaSans -> stringResource(R.string.settings_font_plus_jakarta_sans)
            LauncherFont.System -> stringResource(R.string.settings_system_font_title)
            LauncherFont.Allo -> stringResource(R.string.settings_font_bundled)
        }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun FontSettingsRowPreview() {
    DastLauncherTheme {
        FontSettingsRow(appearance = AppearanceSettings(), onClick = {})
    }
}
