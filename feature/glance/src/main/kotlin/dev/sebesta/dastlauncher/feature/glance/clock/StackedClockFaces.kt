package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle

/** Heavy hours over heavy minutes, one solid colour. */
@Composable
internal fun BoldTwoLineFace(parts: ClockParts, ink: ClockInk, size: ClockSize, modifier: Modifier = Modifier) {
    TwoLineFace(parts, ink, size, ink.primary, modifier)
}

/** Heavy hours in the main colour over minutes in the muted one: the two lines read as two weights of ink. */
@Composable
internal fun TonalTwoLineFace(parts: ClockParts, ink: ClockInk, size: ClockSize, modifier: Modifier = Modifier) {
    TwoLineFace(parts, ink, size, ink.muted, modifier)
}

@Composable
private fun TwoLineFace(
    parts: ClockParts,
    ink: ClockInk,
    size: ClockSize,
    minutesColor: Color,
    modifier: Modifier = Modifier,
) {
    val style = clockTextStyle(size, ClockStep.Large, ClockWeight.Heavy)
    // One block of text, so auto-size gives both lines the same size.
    val text = buildAnnotatedString {
        append(parts.hours)
        append("\n")
        withStyle(SpanStyle(color = minutesColor)) { append(parts.minutes.orEmpty()) }
    }
    ClockText(text, style, ink, modifier, lines = 2)
}
