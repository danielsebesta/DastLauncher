package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.util.lerp
import dev.sebesta.dastlauncher.core.designsystem.component.LetterBubble
import kotlin.math.max

@Composable
fun RailLetterBubble(
    entry: RailEntry,
    controller: RailController,
    top: Float,
    bottom: Float,
    modifier: Modifier = Modifier,
) {
    val glyphColor = MaterialTheme.colorScheme.onPrimary
    LetterBubble(
        letter = entry.label,
        compact = true,
        glyph = railEntryGlyph(entry.kind, glyphColor),
        modifier = Modifier
            .onSizeChanged { controller.bubbleDiameter.floatValue = max(it.width, it.height).toFloat() }
            .graphicsLayer {
                val reveal = controller.strength.value.coerceIn(0f, 1f)
                alpha = reveal
                if (reveal <= 0f) return@graphicsLayer
                val hop = controller.bubble.path.arc(controller.bubble.hop.value)
                val scale =
                    lerp(BUBBLE_HIDDEN_SCALE, 1f, reveal) + POP_GROWTH * controller.bubble.pop.value + HOP_GROWTH * hop
                translationX = controller.bubbleX() - size.width / 2f
                translationY = controller.bubbleY(top, bottom, scale) - size.height / 2f
                scaleX = scale
                scaleY = scale
            }
            .then(modifier),
    )
}

private const val POP_GROWTH = 0.07f

private const val HOP_GROWTH = 0.18f

private const val BUBBLE_HIDDEN_SCALE = 0.5f
