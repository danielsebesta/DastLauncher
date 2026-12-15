package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/**
 * Full-width horizontal group of equal-weight single-choice tiles separated by [Spacing.SegmentedGap] (2 dp),
 * shaped by [connectedButtonShape] (20 dp outer corners, 6 dp inner seams) and at least
 * [Sizes.ConnectedButtonMinHeight] (64 dp) tall.
 *
 * Each tile stacks its optional [icon] (capped at [Sizes.RowIcon], 24 dp) above a centered [label] of up to two
 * lines so narrow multi-tile groups keep labels readable at a large font scale. Active tiles use `primaryContainer` /
 * `onPrimaryContainer`; inactive tiles use `surfaceContainerHigh` / `onSurfaceVariant`. Each tile requires a
 * short label from [label] and exposes `selected` semantics inside a `selectableGroup` for TalkBack. The
 * optional [icon] slot receives both the option and whether it is currently selected so callers can switch
 * glyphs alongside the active content tint provided via `LocalContentColor`.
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
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.SegmentedGap),
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = option == selected
            ConnectedButtonTile(
                optionLabel = label(option),
                isSelected = isSelected,
                enabled = enabled,
                shape = connectedButtonShape(index = index, count = options.size),
                onClick = { onSelect(option) },
                icon = icon?.let { slot -> { slot(option, isSelected) } },
            )
        }
    }
}

@Composable
private fun RowScope.ConnectedButtonTile(
    optionLabel: String,
    isSelected: Boolean,
    enabled: Boolean,
    shape: Shape,
    onClick: () -> Unit,
    icon: (@Composable () -> Unit)?,
) {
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
    val contentColor = if (enabled) baseContentColor else baseContentColor.copy(alpha = DISABLED_CONTENT_ALPHA)
    Surface(
        selected = isSelected,
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .heightIn(min = Sizes.ConnectedButtonMinHeight)
            .semantics { role = Role.RadioButton },
        enabled = enabled,
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Spacing.ExtraSmall, vertical = Spacing.Small),
            verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier.sizeIn(maxWidth = Sizes.RowIcon, maxHeight = Sizes.RowIcon),
                    contentAlignment = Alignment.Center,
                ) {
                    icon()
                }
            }
            Text(
                text = optionLabel,
                style = MaterialTheme.typography.labelLarge.copy(hyphens = Hyphens.Auto),
                textAlign = TextAlign.Center,
                maxLines = OPTION_MAX_LINES,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** A label wraps to a second line, hyphenated where the system can, before it is cut at a large font scale. */
private const val OPTION_MAX_LINES = 2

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
