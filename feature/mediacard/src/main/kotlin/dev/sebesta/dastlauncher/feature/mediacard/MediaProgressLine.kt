package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import dev.sebesta.dastlauncher.core.designsystem.component.WavyProgressBar
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import kotlinx.coroutines.delay
import java.util.Locale

private const val SEEK_SETTLE_MS = 1_500L
private const val MILLIS_PER_SECOND = 1_000L
private const val SECONDS_PER_MINUTE = 60L
private const val SECONDS_PER_HOUR = 3_600L

/** Formats [ms] as `m:ss`, or `h:mm:ss` from one hour up, for the progress state description. */
internal fun formatMediaTime(ms: Long): String {
    val totalSeconds = ms.coerceAtLeast(0L) / MILLIS_PER_SECOND
    val hours = totalSeconds / SECONDS_PER_HOUR
    val minutes = (totalSeconds % SECONDS_PER_HOUR) / SECONDS_PER_MINUTE
    val seconds = totalSeconds % SECONDS_PER_MINUTE
    return if (hours > 0L) {
        String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.ROOT, "%d:%02d", minutes, seconds)
    }
}

/**
 * The progress line: the played part waves while the track plays and lies flat while paused, and it moves on
 * between the player's own position updates. On a player that can seek, a tap or a
 * drag along it moves the track; the line holds the chosen point until the player reports the new position.
 * The seek drag consumes its touches, so it never turns into the card's swipe-to-skip.
 *
 * The drawn fraction springs to the reported one on the spatial scheme, so a new track's reset to the start
 * (and a seek landing) glides back with the cover and text instead of jumping, while ordinary playback is
 * smoothed between reports. Scrubbing snaps, so the line stays under the finger, and reduced motion snaps
 * through the scheme. The spring retargets on every report, so fast skipping never queues resets.
 */
@Composable
internal fun MediaProgressLine(
    progress: MediaCardProgress,
    playing: Boolean,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val seek = rememberSeekState(progress)
    val seekTo = { fraction: Float -> onSeek((fraction * progress.durationMs).toLong()) }
    // The gesture outlives a new position report, so it calls through to the current duration.
    val commit by rememberUpdatedState(seekTo)
    val description = stringResource(R.string.media_card_progress)
    val positionText =
        stringResource(
            R.string.media_card_progress_position,
            formatMediaTime(progress.positionMs),
            formatMediaTime(progress.durationMs),
        )
    val color = MaterialTheme.colorScheme.primary
    val seekable = progress.seekable && progress.durationMs > 0L
    Box(
        modifier = modifier
            .height(Sizes.MinTouchTarget)
            .scrubThumb(fraction = { seek.chosen.takeIf { seek.scrubbing } }, color = color)
            .then(if (seekable) Modifier.seekInput(seek, onSeek = { commit(it) }) else Modifier)
            .semantics {
                contentDescription = description
                stateDescription = positionText
                progressBarRangeInfo = ProgressBarRangeInfo(progress.fraction, 0f..1f)
                if (seekable) {
                    setProgress { target ->
                        seekTo(target.coerceIn(0f, 1f))
                        true
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        ProgressFill(progress = progress, playing = playing, chosen = seek.chosen)
    }
}

/** A short upright bar under the finger, shown only while the line is scrubbed. */
private fun Modifier.scrubThumb(fraction: () -> Float?, color: Color): Modifier = drawWithContent {
    drawContent()
    val chosen = fraction() ?: return@drawWithContent
    val width = Sizes.MediaThumbWidth.toPx()
    val height = Sizes.MediaThumbHeight.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset((size.width - width) * chosen.coerceIn(0f, 1f), (size.height - height) / 2f),
        size = Size(width, height),
        cornerRadius = CornerRadius(width / 2f),
    )
}

/** A tap or a horizontal drag picks a point along the line; the row is always laid out left to right. */
private fun Modifier.seekInput(state: SeekState, onSeek: (Float) -> Unit): Modifier =
    pointerInput(Unit) {
        detectTapGestures { offset ->
            val fraction = (offset.x / size.width).coerceIn(0f, 1f)
            state.chosen = fraction
            onSeek(fraction)
        }
    }.pointerInput(Unit) {
        var fraction = 0f
        detectHorizontalDragGestures(
            onDragStart = { offset ->
                fraction = (offset.x / size.width).coerceIn(0f, 1f)
                state.scrubbing = true
                state.chosen = fraction
            },
            onDragEnd = {
                state.scrubbing = false
                onSeek(fraction)
            },
            onDragCancel = { state.scrubbing = false },
        ) { change, _ ->
            // Consumed here, so the drag moves the track rather than swiping the card away.
            change.consume()
            fraction = (change.position.x / size.width).coerceIn(0f, 1f)
            state.chosen = fraction
        }
    }

/**
 * The player reports its position only when something changes, so a playing track would stand still between
 * reports. The line advances it from the last report by frame time and starts over at every new report.
 */
@Composable
private fun rememberLivePosition(progress: MediaCardProgress, playing: Boolean): State<Long> =
    produceState(progress.positionMs, progress, playing) {
        value = progress.positionMs
        if (!playing || progress.durationMs <= 0L) return@produceState
        val start = withInfiniteAnimationFrameMillis { it }
        while (true) {
            withInfiniteAnimationFrameMillis { now ->
                value = (progress.positionMs + now - start).coerceAtMost(progress.durationMs)
            }
        }
    }

/** The point the user picked along the line, and whether a finger is still on it. */
private class SeekState {
    var chosen by mutableStateOf<Float?>(null)
    var scrubbing by mutableStateOf(false)
}

/** A player may ignore a seek and report nothing new, so the picked point gives way after a short wait. */
@Composable
private fun rememberSeekState(progress: MediaCardProgress): SeekState {
    // One instance for the line's life: the drag detector holds on to it across position reports.
    val state = remember { SeekState() }
    LaunchedEffect(progress) {
        if (!state.scrubbing) state.chosen = null
    }
    LaunchedEffect(state.chosen, state.scrubbing) {
        if (state.chosen != null && !state.scrubbing) {
            delay(SEEK_SETTLE_MS)
            state.chosen = null
        }
    }
    return state
}

@Composable
private fun ProgressFill(progress: MediaCardProgress, playing: Boolean, chosen: Float?) {
    val position by rememberLivePosition(progress, playing)
    val reportedFraction = progress.copy(positionMs = position).fraction
    val drawnFraction by animateFloatAsState(
        targetValue = chosen ?: reportedFraction,
        animationSpec = if (chosen != null) snap() else MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "mediaProgressFraction",
    )
    WavyProgressBar(
        progress = { drawnFraction.coerceIn(0f, 1f) },
        waving = playing && chosen == null,
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth().height(Sizes.MediaProgressHeight),
    )
}
