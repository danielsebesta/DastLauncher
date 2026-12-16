package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.Hyphens
import dev.sebesta.dastlauncher.core.designsystem.R

/**
 * A row that opens another settings page. The chevron belongs only to rows that actually navigate.
 *
 * @param leadingContent a leading element of the caller's own, such as a settings group badge; it replaces [icon].
 * @param trailingContent a trailing element of the caller's own, such as a check mark; it replaces the chevron.
 * @param highlighted whether the row is the one in use among choices: it fills with `secondaryContainer`, the tone of
 *   a selected connected button, so the choice reads at a glance and not only from its check and summary.
 * @param destructive whether the row removes something: title and icon take the `error` role, as the App Sheet's
 *   Uninstall does, so the row is set apart from routine actions by more than its position.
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
    destructive: Boolean = false,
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
        colors = when {
            highlighted -> highlightedListItemColors()
            destructive -> destructiveListItemColors()
            else -> calmListItemColors()
        },
        shapes = calmListItemShapes(),
    ) {
        // A compound longer than the row (German "Benachrichtigungen" at 200 %) breaks at a syllable with a hyphen
        // rather than at whichever letter reaches the edge.
        Text(text = title, style = LocalTextStyle.current.copy(hyphens = Hyphens.Auto))
    }
}
