package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle

/**
 * One block of clock text in the clock's ink. It stays on [lines] lines and, when [fit] is set, steps its size down
 * inside its width rather than wrapping or clipping, as 200 % font scale needs.
 */
@Composable
internal fun ClockText(
    text: AnnotatedString,
    style: TextStyle,
    ink: ClockInk,
    modifier: Modifier = Modifier,
    color: Color = ink.primary,
    lines: Int = 1,
    fit: Boolean = true,
) {
    Text(
        text = text,
        modifier = modifier,
        style = ink.style(style),
        color = color,
        maxLines = lines,
        autoSize = if (fit) clockAutoSize(style) else null,
    )
}

@Composable
internal fun ClockText(
    text: String,
    style: TextStyle,
    ink: ClockInk,
    modifier: Modifier = Modifier,
    color: Color = ink.primary,
    lines: Int = 1,
    fit: Boolean = true,
) {
    ClockText(AnnotatedString(text), style, ink, modifier, color, lines, fit)
}
