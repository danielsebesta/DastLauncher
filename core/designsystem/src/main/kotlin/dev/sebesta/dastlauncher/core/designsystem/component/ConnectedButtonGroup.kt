package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/**
 * Full-width horizontal group of equal-weight single-choice tiles separated by [Spacing.SegmentedGap] (2 dp),
 * shaped by [connectedButtonShape] (the same 20 dp outer corners and 4 dp inner seams as [SegmentedCardGroup])
 * and at least [Sizes.ConnectedButtonMinHeight] (64 dp) tall.
 *
 * Each tile stacks its optional [icon] (capped at [Sizes.RowIcon], 24 dp) above a centred [label] in `labelMedium`
 * that wraps by word, with [Spacing.Small] of air on each side. The selected tile fills with `secondaryContainer`
 * and rounds to a stadium; a pressed tile morphs the same way (see [ConnectedButtonTile]). Inactive tiles use
 * `surfaceContainerHigh` / `onSurfaceVariant`. Each tile's semantics follow its [ConnectedButtonKind] (default
 * [ConnectedButtonKind.Choice]: `selected` inside a `selectableGroup`; a [ConnectedButtonKind.Action] tile is a
 * plain button and never selected). The optional [icon] slot receives both the option and whether it is currently
 * selected so callers can switch glyphs alongside the active content tint provided via `LocalContentColor`.
 *
 * From a font scale of [TWO_COLUMN_FONT_SCALE] the tiles wrap to rows of two, each row its own connected pair,
 * because a word such as "Favourite" no longer fits one of four columns.
 *
 * @param compact a switch between a few modes (the Dast Button's Tap and Swipe up) rather than a row of actions: each
 *   tile is one 48 dp line with the icon beside a `labelLarge` label, so the switch does not outweigh the list it
 *   controls, and the selected stadium leaves no deep wedge beside its neighbour's inner corner.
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
    kind: (T) -> ConnectedButtonKind = { ConnectedButtonKind.Choice },
    compact: Boolean = false,
) {
    val columns = if (LocalDensity.current.fontScale >= TWO_COLUMN_FONT_SCALE) {
        options.size.coerceIn(1, 2)
    } else {
        options.size.coerceAtLeast(1)
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (options.all { kind(it) == ConnectedButtonKind.Choice }) Modifier.selectableGroup() else Modifier),
        verticalArrangement = Arrangement.spacedBy(Spacing.SegmentedGap),
    ) {
        options.chunked(columns).forEach { line ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(Spacing.SegmentedGap),
            ) {
                line.forEachIndexed { index, option ->
                    val tileKind = kind(option)
                    val isSelected = tileKind != ConnectedButtonKind.Action && option == selected
                    ConnectedButtonTile(
                        optionLabel = label(option),
                        isSelected = isSelected,
                        enabled = enabled,
                        kind = tileKind,
                        corners = connectedButtonCorners(segmentedPositionFor(index = index, count = line.size)),
                        onClick = { onSelect(option) },
                        icon = icon?.let { slot -> { slot(option, isSelected) } },
                        compact = compact,
                    )
                }
                repeat(columns - line.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** The font scale from which a tile gets half the width instead of a quarter. */
private const val TWO_COLUMN_FONT_SCALE = 1.3f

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

@Preview(widthDp = 360)
@Composable
private fun CompactConnectedButtonGroupPreview() {
    DastLauncherTheme {
        ConnectedButtonGroup(
            options = listOf("Tap", "Swipe up"),
            selected = "Tap",
            onSelect = {},
            label = { it },
            icon = { _, _ ->
                Icon(
                    painter = painterResource(R.drawable.designsystem_ic_work),
                    contentDescription = null,
                )
            },
            compact = true,
        )
    }
}
