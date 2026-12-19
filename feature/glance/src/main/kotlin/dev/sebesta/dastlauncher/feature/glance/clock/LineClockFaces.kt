package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em

@Composable
internal fun DefaultFace(parts: ClockParts, ink: ClockInk, size: ClockSize, modifier: Modifier = Modifier) {
    ClockText(quietMarker(parts.whole), clockTextStyle(size, ClockStep.Medium, ClockWeight.Semibold), ink, modifier)
}

@Composable
internal fun CompactFace(parts: ClockParts, ink: ClockInk, size: ClockSize, modifier: Modifier = Modifier) {
    ClockText(quietMarker(parts.whole), clockTextStyle(size, ClockStep.Compact, ClockWeight.Semibold), ink, modifier)
}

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

@Composable
internal fun SpacedThinFace(parts: ClockParts, ink: ClockInk, size: ClockSize, modifier: Modifier = Modifier) {
    val style = clockTextStyle(size, ClockStep.Large, ClockWeight.Regular).copy(letterSpacing = SPACED_TRACKING)
    ClockText(parts.hours + ":" + parts.minutes.orEmpty(), style, ink, modifier)
}

private val SPACED_TRACKING = 0.12.em
