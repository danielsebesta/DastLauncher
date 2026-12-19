package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import dev.sebesta.dastlauncher.core.designsystem.shape.letterBubbleShape
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/**
 * The large letter shown clear of the thumb while the rail is scrubbed. It grows with the font scale.
 *
 * Hidden from accessibility services: the rail is the adjustable control and announces the letter itself.
 *
 * @param glyph drawn in place of [letter] when the selected rail entry has no letter, such as the favourites
 *   star; null shows [letter].
 * @param compact the small round bubble beside a scrubbed glyph: [Sizes.LetterBubbleCompact] across at 100 % and
 *   still growing with the font scale; false is the large bubble.
 */
@Composable
fun LetterBubble(
    letter: String,
    modifier: Modifier = Modifier,
    glyph: (@Composable () -> Unit)? = null,
    compact: Boolean = false,
) {
    val minSize = if (compact) Sizes.LetterBubbleCompact else Sizes.LetterBubble
    Box(
        modifier = modifier
            .clearAndSetSemantics { }
            .defaultMinSize(minWidth = minSize, minHeight = minSize)
            .background(MaterialTheme.colorScheme.primaryContainer, if (compact) CircleShape else letterBubbleShape())
            .padding(if (compact) Spacing.ExtraSmall else Spacing.Large),
        contentAlignment = Alignment.Center,
    ) {
        if (glyph != null) {
            glyph()
        } else {
            Text(
                text = letter,
                style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}
