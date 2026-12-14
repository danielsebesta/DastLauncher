package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics

/**
 * A setting with one current value out of several, shown under its title. Tapping opens the choice, usually a
 * dialog or a sheet.
 */
@Composable
fun SettingsValueRow(
    title: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    enabled: Boolean = true,
) {
    ListItem(
        onClick = onClick,
        modifier = modifier.semantics { role = Role.Button },
        enabled = enabled,
        leadingContent = icon?.let { { Icon(painter = it, contentDescription = null) } },
        supportingContent = { Text(text = value) },
        verticalAlignment = Alignment.CenterVertically,
        colors = calmListItemColors(),
        shapes = calmListItemShapes(),
    ) {
        Text(text = title)
    }
}
