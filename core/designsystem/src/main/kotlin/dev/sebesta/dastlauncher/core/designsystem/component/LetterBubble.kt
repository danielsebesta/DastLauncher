package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.shape.letterBubbleShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

@Composable
fun LetterBubble(
    letter: String,
    modifier: Modifier = Modifier,
    glyph: (@Composable () -> Unit)? = null,
    compact: Boolean = false,
) {
    val colours = MaterialTheme.colorScheme
    val container = if (compact) colours.primary else colours.primaryContainer
    val minSize = Sizes.LetterBubble
    Box(
        modifier = modifier
            .clearAndSetSemantics { }
            .then(
                if (compact) {
                    Modifier.size(
                        compactLetterBubbleDiameter(LocalDensity.current),
                    )
                } else {
                    Modifier.defaultMinSize(minSize, minSize)
                },
            )
            .background(container, if (compact) CircleShape else letterBubbleShape())
            .padding(if (compact) 0.dp else Spacing.Large),
        contentAlignment = Alignment.Center,
    ) {
        if (glyph != null) {
            glyph()
        } else {
            Text(
                text = letter,
                style = if (compact) compactLetterStyle() else MaterialTheme.typography.displaySmall,
                color = if (compact) colours.onPrimary else colours.onPrimaryContainer,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

fun compactLetterBubbleDiameter(density: Density): Dp =
    Sizes.LetterBubbleCompact * density.fontScale.coerceAtLeast(1f)

@Composable
private fun compactLetterStyle(): TextStyle {
    val style = MaterialTheme.typography.headlineMedium
    return style.copy(lineHeight = style.fontSize, fontWeight = FontWeight.Medium)
}

@Preview
@Composable
private fun CompactLetterBubblePreview() {
    DastLauncherTheme { LetterBubble(letter = "L", compact = true) }
}
