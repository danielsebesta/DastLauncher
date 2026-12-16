package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import dev.sebesta.dastlauncher.core.designsystem.R

/**
 * A row that opens another settings page. The chevron belongs only to rows that actually navigate.
 *
 * @param leadingContent a leading element of the caller's own, such as a settings group badge; it replaces [icon].
 * @param trailingContent a trailing element of the caller's own, such as a check mark; it replaces the chevron.
 * @param highlighted whether the row is the one in use among choices: it fills with `secondaryContainer`, the tone of
 *   a selected connected button, so the choice reads at a glance and not only from its check and summary.
 */
@Composable
fun SettingsNavigationRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    icon: Painter? = null,
    enabled: Boolean = true,
    showChevron: Boolean = true,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    highlighted: Boolean = false,
) {
    ListItem(
        onClick = onClick,
        modifier = modifier.semantics { role = Role.Button },
        enabled = enabled,
        leadingContent = leadingContent ?: icon?.let { { Icon(painter = it, contentDescription = null) } },
        trailingContent = trailingContent ?: if (showChevron) {
            { Icon(painter = painterResource(R.drawable.designsystem_ic_chevron_end), contentDescription = null) }
        } else {
            null
        },
        supportingContent = summary?.let { { Text(text = it) } },
        verticalAlignment = Alignment.CenterVertically,
        colors = if (highlighted) highlightedListItemColors() else calmListItemColors(),
        shapes = calmListItemShapes(),
    ) {
        Text(text = title)
    }
}
