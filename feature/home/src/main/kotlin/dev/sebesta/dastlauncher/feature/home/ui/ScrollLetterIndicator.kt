package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.component.LetterBubble
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.rail.RailEntry
import dev.sebesta.dastlauncher.feature.home.rail.RailEntryKind
import kotlinx.coroutines.delay

/**
 * The letter the list is at while it scrolls, in the middle of the window beside the rail, so it is seen in a short
 * landscape window where the rail's own glyphs sit low. It stays a moment after the scroll stops, then fades out; the
 * rail's scrub bubble takes over while a finger is on the strip.
 */
@Composable
internal fun ScrollLetterIndicator(
    entry: RailEntry?,
    scrolling: Boolean,
    scrubbing: Boolean,
    thumbSide: ThumbSide,
    stripWidthDp: Int,
    modifier: Modifier = Modifier,
) {
    var lingering by remember { mutableStateOf(false) }
    LaunchedEffect(scrolling) {
        if (scrolling) {
            lingering = true
        } else {
            delay(HomeTokens.SCROLL_LETTER_LINGER_MS)
            lingering = false
        }
    }
    var shown by remember { mutableStateOf(entry) }
    if (entry != null) shown = entry
    val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val onRight = thumbSide == ThumbSide.Right
    val gap = stripWidthDp.dp + HomeTokens.BubbleGap
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(start = if (onRight) 0.dp else gap, end = if (onRight) gap else 0.dp),
        contentAlignment = if (onRight) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        AnimatedVisibility(
            visible = lingering && !scrubbing && entry != null && entry.kind != RailEntryKind.Favourites,
            enter = fadeIn(effects),
            exit = fadeOut(effects),
            label = "scroll letter",
        ) {
            val current = shown
            if (current != null) {
                LetterBubble(
                    letter = current.label,
                    glyph = railEntryGlyph(current.kind, MaterialTheme.colorScheme.onPrimaryContainer),
                )
            }
        }
    }
}

/** The glyph a rail entry draws instead of a letter: the star, the gear, or none for a letter section. */
@Composable
internal fun railEntryGlyph(kind: RailEntryKind, color: Color): (@Composable () -> Unit)? =
    when (kind) {
        RailEntryKind.Favourites -> {
            { StarGlyph(color) }
        }

        RailEntryKind.Settings -> {
            { GearGlyph(color) }
        }

        else -> null
    }

@Preview(widthDp = 360, heightDp = 240)
@Composable
private fun ScrollLetterIndicatorPreview() {
    DastLauncherTheme {
        ScrollLetterIndicator(
            entry = RailEntry(key = "M", label = "M", kind = RailEntryKind.Section),
            scrolling = true,
            scrubbing = false,
            thumbSide = ThumbSide.Right,
            stripWidthDp = 48,
        )
    }
}
