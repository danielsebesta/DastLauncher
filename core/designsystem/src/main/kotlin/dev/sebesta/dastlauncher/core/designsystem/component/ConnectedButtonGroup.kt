package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/**
 * Full-width horizontal group of equal-weight single-choice tiles separated by [Spacing.SegmentedGap] (2 dp),
 * shaped by [connectedButtonShape] (20 dp outer corners, 6 dp inner seams) and at least
 * [Sizes.ConnectedButtonMinHeight] (56 dp) tall.
 *
 * Active tiles use `primaryContainer` / `onPrimaryContainer`; inactive tiles use `surfaceContainerHigh` /
 * `onSurfaceVariant`. Each tile requires a 1-line label from [label] and exposes `selected` semantics inside
 * a `selectableGroup` for TalkBack. The optional [icon] slot receives both the option and whether it is
 * currently selected so callers can switch glyphs alongside the active content tint provided via
 * `LocalContentColor`.
 */
@Composable
fun <T> ConnectedButtonGroup(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    icon: (@Composable (option: T, selected: Boolean) -> Unit)? = null,
    enabled: Boolean = true,
) {
    Row(
        modifier = modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.SegmentedGap),
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = option == selected
            val containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            }
            val baseContentColor = if (isSelected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
            val contentColor = if (enabled) {
                baseContentColor
            } else {
                baseContentColor.copy(alpha = DISABLED_CONTENT_ALPHA)
            }
            val optionLabel = label(option)
            Surface(
                selected = isSelected,
                onClick = { onSelect(option) },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = Sizes.ConnectedButtonMinHeight)
                    .semantics { role = Role.RadioButton },
                enabled = enabled,
                shape = connectedButtonShape(index = index, count = options.size),
                color = containerColor,
                contentColor = contentColor,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = Spacing.Medium, vertical = Spacing.Small),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.Small, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (icon != null) {
                        icon(option, isSelected)
                    }
                    Text(
                        text = optionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun ConnectedButtonGroupPreview() {
    val options = listOf("Left", "Right")
    DastLauncherTheme {
        ConnectedButtonGroup(
            options = options,
            selected = "Left",
            onSelect = {},
            label = { it },
            icon = { _, _ ->
                Icon(
                    painter = painterResource(R.drawable.designsystem_ic_work),
                    contentDescription = null,
                )
            },
        )
    }
}
