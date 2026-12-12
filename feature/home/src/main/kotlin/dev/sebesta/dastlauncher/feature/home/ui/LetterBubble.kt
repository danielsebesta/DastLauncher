package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.feature.home.rail.BubbleLayout
import dev.sebesta.dastlauncher.feature.home.rail.RailEntry
import dev.sebesta.dastlauncher.feature.home.rail.RailEntryKind
import dev.sebesta.dastlauncher.feature.home.rail.RailLayout
import dev.sebesta.dastlauncher.feature.home.rail.WaveReach
import kotlin.math.roundToInt

private const val PREVIEW_ENTRY = 8

/** The bubble that names the selected entry, kept inward of the wave and above the thumb (spec rule 28). */
@Composable
internal fun LetterBubble(
    entry: RailEntry?,
    layout: RailLayout,
    controller: RailController,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val size = HomeTokens.BubbleSize * density.fontScale.coerceIn(1f, HomeTokens.MAX_BUBBLE_FONT_SCALE)
    val diameter = with(density) { size.toPx() }
    val gap = with(density) { HomeTokens.BubbleGap.toPx() }
    val lift = with(density) { HomeTokens.BubbleLift.toPx() }
    val reach = WaveReach(
        base = with(density) { HomeTokens.WaveBase.toPx() },
        deadZone = with(density) { HomeTokens.WaveDeadZone.toPx() },
        cap = with(density) { HomeTokens.WaveCap.toPx() },
        share = waveShare(DastTheme.reducedEffects),
    )

    Surface(
        modifier = modifier
            .offset {
                val placement = BubbleLayout.place(
                    fingerY = controller.fingerY.floatValue,
                    diameter = diameter,
                    gap = gap,
                    lift = lift,
                    waveReach = reach.at(controller.edgeDistance.floatValue),
                    layout = layout,
                )
                IntOffset(
                    (placement.centerX - diameter / 2f).roundToInt(),
                    (placement.centerY - diameter / 2f).roundToInt(),
                )
            }
            .size(size)
            .graphicsLayer { alpha = controller.strength.value.coerceIn(0f, 1f) },
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (entry?.kind == RailEntryKind.Favourites) {
                StarGlyph(MaterialTheme.colorScheme.onPrimaryContainer)
            } else if (entry != null) {
                Text(entry.label, style = MaterialTheme.typography.headlineMedium)
            }
        }
    }
}

@Composable
internal fun StarGlyph(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(HomeTokens.BubbleGlyphSize)) {
        drawStarGlyph(Offset(size.width / 2f, size.height / 2f), size.width, color, alpha = 1f, filled = true)
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun LetterBubblePreview() {
    DastLauncherTheme {
        val preview = rememberRailPreviewState(fingerAtEntry = PREVIEW_ENTRY)
        Box(Modifier.fillMaxSize()) {
            LetterBubble(preview.entries[PREVIEW_ENTRY], preview.layout, preview.controller)
        }
    }
}

@Preview
@Composable
private fun StarGlyphPreview() {
    DastLauncherTheme { StarGlyph(MaterialTheme.colorScheme.onSurface) }
}
