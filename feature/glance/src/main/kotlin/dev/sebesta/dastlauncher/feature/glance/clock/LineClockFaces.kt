package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em

/** The device's time as written, on one line, with an AM/PM marker at half size. */
@Composable
internal fun DefaultFace(parts: ClockParts, ink: ClockInk, size: ClockSize, modifier: Modifier = Modifier) {
    ClockText(quietMarker(parts.whole), clockTextStyle(size, ClockStep.Medium, ClockWeight.Semibold), ink, modifier)
}

/** The time on one line at a smaller step than [DefaultFace]: a quiet clock for a minimal Home. */
@Composable
internal fun CompactFace(parts: ClockParts, ink: ClockInk, size: ClockSize, modifier: Modifier = Modifier) {
    ClockText(quietMarker(parts.whole), clockTextStyle(size, ClockStep.Compact, ClockWeight.Semibold), ink, modifier)
}

/** Hours heavy and minutes regular, on one line: the weight does the work of the colon. */
@Composable
internal fun WeightContrastFace(parts: ClockParts, ink: ClockInk, size: ClockSize, modifier: Modifier = Modifier) {
    val regular = clockTextStyle(size, ClockStep.Large, ClockWeight.Regular).toSpanStyle()
        .copy(fontSize = TextUnit.Unspecified)
    val text = buildAnnotatedString {
        append(parts.hours)
        withStyle(regular) { append(":${parts.minutes.orEmpty()}") }
    }
    ClockText(text, clockTextStyle(size, ClockStep.Large, ClockWeight.Heavy), ink, modifier)
}

/** Regular-weight digits, the lightest the theme sets, with open but even gaps between them. */
@Composable
internal fun SpacedThinFace(parts: ClockParts, ink: ClockInk, size: ClockSize, modifier: Modifier = Modifier) {
    val style = clockTextStyle(size, ClockStep.Large, ClockWeight.Regular).copy(letterSpacing = SPACED_TRACKING)
    ClockText(parts.hours + ":" + parts.minutes.orEmpty(), style, ink, modifier)
}

private val SPACED_TRACKING = 0.12.em
