package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/** Hours and minutes either side of a hairline rule, a little shorter than the digits and in the muted ink. */
@Composable
internal fun DividerFace(parts: ClockParts, ink: ClockInk, size: ClockSize, modifier: Modifier = Modifier) {
    val style = clockTextStyle(size, ClockStep.Medium, ClockWeight.Semibold)
    Row(
        modifier = modifier.height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        ClockText(parts.hours, style, ink, fit = false)
        VerticalDivider(
            modifier = Modifier.fillMaxHeight(RULE_HEIGHT_FRACTION),
            thickness = Sizes.Stroke,
            color = ink.muted,
        )
        ClockText(parts.minutes.orEmpty(), style, ink, fit = false)
    }
}

private const val RULE_HEIGHT_FRACTION = 0.7f
