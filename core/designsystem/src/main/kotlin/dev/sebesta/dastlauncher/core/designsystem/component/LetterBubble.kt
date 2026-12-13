package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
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
 */
@Composable
fun LetterBubble(
    letter: String,
    modifier: Modifier = Modifier,
    glyph: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier = modifier
            .clearAndSetSemantics { }
            .defaultMinSize(minWidth = Sizes.LetterBubble, minHeight = Sizes.LetterBubble)
            .background(MaterialTheme.colorScheme.primaryContainer, letterBubbleShape())
            .padding(Spacing.Large),
        contentAlignment = Alignment.Center,
    ) {
        if (glyph != null) {
            glyph()
        } else {
            Text(
                text = letter,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}
