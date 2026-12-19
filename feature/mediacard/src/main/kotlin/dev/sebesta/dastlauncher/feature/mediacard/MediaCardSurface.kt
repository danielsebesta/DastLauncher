package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import kotlin.math.abs

/**
 * The card's container and its gestures: a tap on any part without its own control toggles play or pause, a long
 * press opens the player and a horizontal swipe skips. The detectors sit on the parent of [content], so a swipe
 * that starts on the title or the cover counts too, while the seek line consumes its own drag first.
 */
@Composable
internal fun MediaCardSurface(
    onEvent: (MediaCardEvent) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    var swipeOffset by remember { mutableFloatStateOf(0f) }
    val thresholdPx = with(LocalDensity.current) { Sizes.MediaSwipeThreshold.toPx() }
    val haptics = LocalHapticFeedback.current
    val dispatch by rememberUpdatedState(onEvent)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Box(
            modifier = Modifier
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { dispatch(MediaCardEvent.PlayPause) },
                        onLongPress = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            dispatch(MediaCardEvent.OpenSession)
                        },
                    )
                }
                .pointerInput(thresholdPx) {
                    detectHorizontalDragGestures(
                        onDragStart = { swipeOffset = 0f },
                        onDragEnd = {
                            when (mediaSwipeAction(swipeOffset, thresholdPx)) {
                                MediaSwipeAction.Next -> dispatch(MediaCardEvent.Next)
                                MediaSwipeAction.Previous -> dispatch(MediaCardEvent.Previous)
                                MediaSwipeAction.None -> Unit
                            }
                            swipeOffset = 0f
                        },
                        onDragCancel = { swipeOffset = 0f },
                    ) { change, amount ->
                        change.consume()
                        val wasPast = abs(swipeOffset) >= thresholdPx
                        swipeOffset += amount
                        if (!wasPast && abs(swipeOffset) >= thresholdPx) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    }
                },
        ) {
            Box(modifier = Modifier.graphicsLayer { translationX = swipeOffset * SWIPE_FOLLOW_SHARE }) {
                content()
            }
            SkipHint(offsetPx = swipeOffset, thresholdPx = thresholdPx, modifier = Modifier.matchParentSize())
        }
    }
}

/** The skip icon that fades in on the side the swipe is heading to, once the drag is under way. */
@Composable
private fun SkipHint(offsetPx: Float, thresholdPx: Float, modifier: Modifier = Modifier) {
    val progress = mediaSwipeProgress(offsetPx, thresholdPx)
    if (progress == 0f) return
    val next = progress < 0f
    Box(
        modifier = modifier.padding(horizontal = Spacing.ExtraSmall),
        contentAlignment = if (next) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Icon(
            painter = painterResource(
                if (next) R.drawable.mediacard_ic_skip_next else R.drawable.mediacard_ic_skip_previous,
            ),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = abs(progress)),
            modifier = Modifier.size(Sizes.RowIcon),
        )
    }
}

// The content follows the finger at a reduced share, so the skip reads as a nudge rather than a dismissal.
private const val SWIPE_FOLLOW_SHARE = 0.35f
