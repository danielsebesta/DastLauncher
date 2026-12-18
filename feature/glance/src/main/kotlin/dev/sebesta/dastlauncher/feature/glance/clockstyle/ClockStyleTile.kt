package dev.sebesta.dastlauncher.feature.glance.clockstyle

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.glance.DotMatrixClockOptions
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.clock.ClockFace
import dev.sebesta.dastlauncher.feature.glance.clock.ClockSize
import dev.sebesta.dastlauncher.feature.glance.clock.surfaceInk

/**
 * One choice in the clock-style grid: the style drawn with the real time over its name. It is a radio choice, so
 * TalkBack says its name and whether it is selected; the live preview is decoration and stays silent. The selection
 * shows as a check and an outline as well as a colour.
 */
@Composable
internal fun ClockStyleTile(
    style: GlanceClockStyle,
    clock: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    dotMatrix: DotMatrixClockOptions = DotMatrixClockOptions(),
) {
    val shape = MaterialTheme.shapes.large
    val colors = MaterialTheme.colorScheme
    val outline = if (selected) {
        BorderStroke(
            Sizes.StrokeThick,
            colors.primary,
        )
    } else {
        BorderStroke(Sizes.Stroke, colors.outlineVariant)
    }
    Column(
        modifier = modifier
            .clip(shape)
            .background(if (selected) colors.secondaryContainer else colors.surfaceContainerHigh)
            .border(outline, shape)
            .selectable(selected = selected, onClick = onSelect, role = Role.RadioButton)
            .defaultMinSize(minHeight = Sizes.MinTouchTarget)
            .padding(Spacing.Medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().heightIn(min = Sizes.LetterBubble),
            contentAlignment = Alignment.Center,
        ) {
            // The tile previews the dots at the user's brightness and size, but never ticks seconds or carries
            // the date: it is a still choice among styles, and the header is where those two live.
            ClockFace(
                style = style,
                clock = clock,
                ink = surfaceInk(),
                size = ClockSize.Tile,
                dotMatrix = dotMatrix.copy(showSeconds = false, showDate = false),
            )
        }
        Row(
            // The check icon is taller than the label line; every tile reserves its height so the selected one is
            // not the tallest in its row.
            modifier = Modifier.heightIn(min = Sizes.RowIcon),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        ) {
            Text(
                text = stringResource(style.labelRes()),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) colors.onSecondaryContainer else colors.onSurface,
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(Sizes.RowIcon),
                    tint = colors.primary,
                )
            }
        }
    }
}

@Preview(widthDp = 180)
@Composable
private fun ClockStyleTilePreview() {
    DastLauncherTheme {
        ClockStyleTile(
            style = GlanceClockStyle.BoldTwoLine,
            clock = "14:30",
            selected = true,
            onSelect = {},
        )
    }
}
