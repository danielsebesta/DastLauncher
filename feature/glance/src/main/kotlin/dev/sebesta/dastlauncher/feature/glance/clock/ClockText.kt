package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle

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
