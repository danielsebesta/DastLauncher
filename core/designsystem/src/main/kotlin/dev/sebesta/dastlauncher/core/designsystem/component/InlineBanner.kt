package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/**
 * A prompt inside the content it is about, such as a missing permission in a search category. Material 3 has
 * no banner component, so this is an outlined card with two text buttons. TalkBack reads it as one group.
 *
 * @param confirmLabel the action that fixes the situation ("Allow").
 * @param dismissLabel the way out ("Turn off", "Not now").
 */
@Composable
fun InlineBanner(
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    dismissLabel: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    icon: Painter? = null,
) {
    OutlinedCard(modifier = modifier.fillMaxWidth().semantics { isTraversalGroup = true }) {
        Row(
            modifier = Modifier.padding(start = Spacing.Large, top = Spacing.Large, end = Spacing.Large),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Large),
        ) {
            if (icon != null) {
                Icon(painter = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall)) {
                if (title != null) Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(Spacing.Small),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Small, Alignment.End),
        ) {
            TextButton(onClick = onDismiss) { Text(text = dismissLabel) }
            TextButton(onClick = onConfirm) { Text(text = confirmLabel) }
        }
    }
}
