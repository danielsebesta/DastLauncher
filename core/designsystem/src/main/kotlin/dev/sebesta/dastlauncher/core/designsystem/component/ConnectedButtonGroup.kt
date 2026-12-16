package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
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
 * because a word such as "Favourite" no longer fits one of four columns. They wrap the same way at any scale when a
 * label holds a word wider than its tile (German "Ausblenden"), which would otherwise break between two letters.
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
    val labels = options.map { label(it) }
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val columns = rememberColumns(labels, constraints.maxWidth, compact = compact, hasIcon = icon != null)
        ConnectedButtonRows(options, columns, labels, selected, onSelect, icon, enabled, kind, compact)
    }
}

@Composable
private fun <T> ConnectedButtonRows(
    options: List<T>,
    columns: Int,
    labels: List<String>,
    selected: T,
    onSelect: (T) -> Unit,
    icon: (@Composable (option: T, selected: Boolean) -> Unit)?,
    enabled: Boolean,
    kind: (T) -> ConnectedButtonKind,
    compact: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (options.all { kind(it) == ConnectedButtonKind.Choice }) Modifier.selectableGroup() else Modifier),
        verticalArrangement = Arrangement.spacedBy(Spacing.SegmentedGap),
    ) {
        options.indices.chunked(columns).forEach { line ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(Spacing.SegmentedGap),
            ) {
                line.forEachIndexed { index, optionIndex ->
                    val option = options[optionIndex]
                    val tileKind = kind(option)
                    val isSelected = tileKind != ConnectedButtonKind.Action && option == selected
                    ConnectedButtonTile(
                        optionLabel = labels[optionIndex],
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

/**
 * One tile per option in a single row, or rows of two from [TWO_COLUMN_FONT_SCALE] or when a word of a label does not
 * fit the narrower tile in one line.
 */
@Composable
private fun rememberColumns(
    labels: List<String>,
    widthPx: Int,
    compact: Boolean,
    hasIcon: Boolean,
): Int {
    val density = LocalDensity.current
    val all = labels.size.coerceAtLeast(1)
    val wrapped = labels.size.coerceIn(1, 2)
    if (density.fontScale >= TWO_COLUMN_FONT_SCALE) return wrapped
    val measurer = rememberTextMeasurer()
    val style = if (compact) MaterialTheme.typography.labelLarge else MaterialTheme.typography.labelMedium
    return remember(labels, widthPx, style, density, compact, hasIcon) {
        val gapsPx = with(density) { Spacing.SegmentedGap.roundToPx() } * (all - 1)
        val paddingPx = with(density) { (if (compact) Spacing.Medium else Spacing.Small).roundToPx() } * 2
        val iconReservePx = if (compact && hasIcon) {
            with(density) { (Sizes.SmallIcon + Spacing.Small).roundToPx() }
        } else {
            0
        }
        val textWidthPx = ((widthPx - gapsPx) / all - paddingPx - iconReservePx).coerceAtLeast(0)
        val wordsFit = labels.flatMap { it.split(' ') }.filter { it.isNotBlank() }.all { word ->
            !measurer.measure(
                text = word,
                style = style,
                maxLines = 1,
                constraints = Constraints(maxWidth = textWidthPx),
            ).hasVisualOverflow
        }
        if (widthPx == Constraints.Infinity || wordsFit) all else wrapped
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
