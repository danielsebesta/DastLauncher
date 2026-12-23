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

@Composable
fun SettingsNavigationRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    icon: Painter? = null,
    enabled: Boolean = true,
    showChevron: Boolean = false,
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
        Text(text = title, style = LocalTextStyle.current.copy(hyphens = Hyphens.Auto))
    }
}
