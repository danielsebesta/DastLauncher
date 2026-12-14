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
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.feature.settings.R

/**
 * The font-size row (parity C7): the title, a live line of text drawn at the current size so the choice is felt
 * before it is picked, and the current step at the end. Tapping opens the choice dialog.
 */
@Composable
internal fun FontSizeSettingsRow(
    fontSize: FontSize,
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
                text = stringResource(R.string.settings_font_size_preview),
                style = MaterialTheme.typography.bodyLarge,
            )
        },
        trailingContent = {
            Text(
                text = stringResource(fontSize.label()),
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
        Text(text = stringResource(R.string.settings_font_size_title))
    }
}

/** The four-step choice dialog the font-size row opens. */
@Composable
internal fun FontSizeChoiceDialog(selected: FontSize, onSelect: (FontSize) -> Unit, onDismiss: () -> Unit) {
    SettingsChoiceDialog(
        title = stringResource(R.string.settings_font_size_title),
        choices = FontSize.entries.map { SettingsChoice(it, stringResource(it.label())) },
        selected = selected,
        onSelect = onSelect,
        onDismiss = onDismiss,
    )
}
