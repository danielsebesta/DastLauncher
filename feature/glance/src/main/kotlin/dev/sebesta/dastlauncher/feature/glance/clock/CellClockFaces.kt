package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.em
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/** The digits in outlined cells: the hours in one row, the minutes in the next. */
@Composable
internal fun DigitGridFace(parts: ClockParts, ink: ClockInk, size: ClockSize, modifier: Modifier = Modifier) {
    val style = clockTextStyle(size, ClockStep.Medium, ClockWeight.Heavy)
    val shape = MaterialTheme.shapes.large
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall)) {
        listOf(parts.hourDigits, parts.minuteDigits).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall)) {
                row.forEach { digit ->
                    Box(
                        modifier = Modifier
                            .border(Sizes.StrokeThick, ink.secondary, shape)
                            .padding(horizontal = Spacing.Small, vertical = Spacing.ExtraSmall),
                        contentAlignment = Alignment.Center,
                    ) {
                        ClockText(digit, style, ink, fit = false)
                    }
                }
            }
        }
    }
}

/** The time on one line inside an outlined pill. */
@Composable
internal fun PillFace(parts: ClockParts, ink: ClockInk, size: ClockSize, modifier: Modifier = Modifier) {
    val style = clockTextStyle(size, ClockStep.Small, ClockWeight.Semibold).copy(letterSpacing = PILL_TRACKING)
    Box(
        modifier = modifier
            .border(Sizes.StrokeThick, ink.primary, MaterialTheme.shapes.extraLarge)
            .padding(horizontal = Spacing.Large, vertical = Spacing.Small),
    ) {
        ClockText(parts.hours + ":" + parts.minutes.orEmpty(), style, ink)
    }
}

private val PILL_TRACKING = 0.1.em

/** Heavy hours with the minutes small and raised beside them. */
@Composable
internal fun SideMinutesFace(parts: ClockParts, ink: ClockInk, size: ClockSize, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.Top) {
        ClockText(parts.hours, clockTextStyle(size, ClockStep.Large, ClockWeight.Heavy), ink, fit = false)
        ClockText(
            text = parts.minutes.orEmpty(),
            style = clockTextStyle(size, ClockStep.Small, ClockWeight.Regular),
            ink = ink,
            modifier = Modifier.padding(start = Spacing.ExtraSmall, top = Spacing.Small),
            color = ink.secondary,
            fit = false,
        )
    }
}

/** Hours and minutes either side of a thin vertical rule. */
@Composable
internal fun DividerFace(parts: ClockParts, ink: ClockInk, size: ClockSize, modifier: Modifier = Modifier) {
    val style = clockTextStyle(size, ClockStep.Medium, ClockWeight.Semibold)
    Row(
        modifier = modifier.height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        ClockText(parts.hours, style, ink, fit = false)
        VerticalDivider(modifier = Modifier.fillMaxHeight(), thickness = Sizes.StrokeThick, color = ink.secondary)
        ClockText(parts.minutes.orEmpty(), style, ink, fit = false)
    }
}
