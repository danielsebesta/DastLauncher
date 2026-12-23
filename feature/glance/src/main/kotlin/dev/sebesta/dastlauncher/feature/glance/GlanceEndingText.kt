package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

internal const val GLANCE_MAX_LINES = 2

private const val SEPARATOR = "\u00A0\u00B7\u00A0"
private const val ELLIPSIS = "\u2026"

@Composable
internal fun GlanceEndingText(title: String, ending: String, style: TextStyle, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    BoxWithConstraints {
        val width = constraints.maxWidth
        val shown = remember(measurer, title, ending, style, width) {
            measurer.withWholeEnding(title, SEPARATOR + ending, style, Constraints(maxWidth = width))
        }
        Text(
            text = shown,
            modifier = modifier,
            style = style,
            color = DastTheme.onWallpaperColors.onWallpaperVariant,
            maxLines = GLANCE_MAX_LINES,
        )
    }
}

private fun TextMeasurer.withWholeEnding(
    title: String,
    ending: String,
    style: TextStyle,
    constraints: Constraints,
): String {
    fun fits(text: String) = measure(text, style, constraints = constraints).lineCount <= GLANCE_MAX_LINES
    if (fits(title + ending)) return title + ending
    var shortest = 0
    var longest = title.length
    while (shortest < longest) {
        val middle = (shortest + longest + 1) / 2
        if (fits(title.shortenedTo(middle) + ending)) shortest = middle else longest = middle - 1
    }
    return title.shortenedTo(shortest) + ending
}

private fun String.shortenedTo(length: Int): String {
    val end = if (length > 0 && this[length - 1].isHighSurrogate()) length - 1 else length
    return take(end).trimEnd() + ELLIPSIS
}

@Preview(widthDp = 240)
@Composable
private fun GlanceEndingTextPreview() {
    DastLauncherTheme {
        GlanceEndingText(
            title = "Quarterly planning with the whole design team",
            ending = "16:30",
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
