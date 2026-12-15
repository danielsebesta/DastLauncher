package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes

/** Heavy hours over heavy minutes, one solid colour. */
@Composable
internal fun BoldTwoLineFace(parts: ClockParts, ink: ClockInk, size: ClockSize, modifier: Modifier = Modifier) {
    TwoLineFace(parts, ink, size, ink.primary, modifier)
}

/** Hours over minutes drawn as outlines only. */
@Composable
internal fun OutlineTwoLineFace(parts: ClockParts, ink: ClockInk, size: ClockSize, modifier: Modifier = Modifier) {
    val stroke = with(LocalDensity.current) { Stroke(width = Sizes.StrokeThick.toPx() * 2, join = StrokeJoin.Round) }
    TwoLineFace(parts, ink, size, ink.primary, modifier, outline = stroke)
}

/** Heavy hours in the main colour over minutes in the quieter one. */
@Composable
internal fun TonalTwoLineFace(parts: ClockParts, ink: ClockInk, size: ClockSize, modifier: Modifier = Modifier) {
    TwoLineFace(parts, ink, size, ink.secondary, modifier)
}

@Composable
private fun TwoLineFace(
    parts: ClockParts,
    ink: ClockInk,
    size: ClockSize,
    minutesColor: Color,
    modifier: Modifier = Modifier,
    outline: Stroke? = null,
) {
    val heavy = clockTextStyle(size, ClockStep.Large, ClockWeight.Heavy)
    val style = if (outline == null) heavy else heavy.copy(drawStyle = outline)
    // One block of text, so auto-size gives both lines the same size.
    val text = buildAnnotatedString {
        append(parts.hours)
        append("\n")
        withStyle(SpanStyle(color = minutesColor)) { append(parts.minutes.orEmpty()) }
    }
    ClockText(text, style, ink, modifier, lines = 2)
}

/** Every digit on a line of its own: hours heavy, minutes regular. */
@Composable
internal fun VerticalColumnFace(parts: ClockParts, ink: ClockInk, size: ClockSize, modifier: Modifier = Modifier) {
    val heavy = clockTextStyle(size, ClockStep.Small, ClockWeight.Heavy)
    val regular = clockTextStyle(size, ClockStep.Small, ClockWeight.Regular).toSpanStyle()
        .copy(fontSize = TextUnit.Unspecified, color = ink.secondary)
    val hourCount = parts.hourDigits.size
    val text = buildAnnotatedString {
        parts.digits.forEachIndexed { index, digit ->
            if (index > 0) append("\n")
            if (index < hourCount) append(digit) else withStyle(regular) { append(digit) }
        }
    }
    ClockText(text, heavy, ink, modifier, lines = parts.digits.size, fit = false)
}
