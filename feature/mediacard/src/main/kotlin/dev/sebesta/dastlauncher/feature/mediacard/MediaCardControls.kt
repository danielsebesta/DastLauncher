package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import dev.sebesta.dastlauncher.core.designsystem.component.WavyProgressBar
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import java.util.Locale

private const val PROGRESS_TRACK_ALPHA = 0.35f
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

/** The big play and pause pill beside the title, the card's main action. */
@Composable
internal fun PlayPauseButton(
    transport: MediaCardTransport,
    onEvent: (MediaCardEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(if (transport.isPlaying) R.string.media_card_pause else R.string.media_card_play)
    FilledIconButton(
        onClick = { onEvent(MediaCardEvent.PlayPause) },
        enabled = transport.playPauseEnabled,
        shape = MaterialTheme.shapes.large,
        modifier = modifier.size(width = Sizes.MediaPlayButtonWidth, height = Sizes.MediaPlayButtonHeight),
    ) {
        Icon(
            painter = painterResource(
                if (transport.isPlaying) R.drawable.mediacard_ic_pause else R.drawable.mediacard_ic_play,
            ),
            contentDescription = label,
        )
    }
}

/** Previous, the progress line and next, with stop at the end for players that offer it. */
@Composable
internal fun TransportRow(
    state: MediaCardState,
    onEvent: (MediaCardEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val transport = state.transport
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (transport.showPrevious) {
            TransportIconButton(
                icon = R.drawable.mediacard_ic_skip_previous,
                label = stringResource(R.string.media_card_previous),
                enabled = transport.previousEnabled,
                onClick = { onEvent(MediaCardEvent.Previous) },
            )
        }
        val progress = state.progress
        if (progress != null) {
            MediaProgressLine(
                progress = progress,
                playing = transport.isPlaying,
                onSeek = { onEvent(MediaCardEvent.SeekTo(it)) },
                modifier = Modifier.weight(1f),
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }
        if (transport.showNext) {
            TransportIconButton(
                icon = R.drawable.mediacard_ic_skip_next,
                label = stringResource(R.string.media_card_next),
                enabled = transport.nextEnabled,
                onClick = { onEvent(MediaCardEvent.Next) },
            )
        }
        if (transport.showStop) {
            TransportIconButton(
                icon = R.drawable.mediacard_ic_stop,
                label = stringResource(R.string.media_card_stop),
                enabled = transport.stopEnabled,
                onClick = { onEvent(MediaCardEvent.Stop) },
            )
        }
    }
}

@Composable
private fun TransportIconButton(
    icon: Int,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(Sizes.MinTouchTarget)) {
        Icon(painter = painterResource(icon), contentDescription = label)
    }
}

/**
 * The squiggly line: the played part always carries the wave, animated while the track plays and still while
 * paused, and it moves on between the player's own position updates. On a player that can seek, a tap or a
 * drag along it moves the track; the line holds the chosen point until the player reports the new position.
 * The seek drag consumes its touches, so it never turns into the card's swipe-to-skip.
 *
 * The drawn fraction springs to the reported one on the spatial scheme, so a new track's reset to the start
 * (and a seek landing) glides back with the cover and text instead of jumping, while ordinary playback is
 * smoothed between reports. Scrubbing snaps, so the line stays under the finger, and reduced motion snaps
 * through the scheme. The spring retargets on every report, so fast skipping never queues resets.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MediaProgressLine(
    progress: MediaCardProgress,
    playing: Boolean,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val position by rememberLivePosition(progress, playing)
    var chosen by remember(progress) { mutableStateOf<Float?>(null) }
    val seekTo = { fraction: Float -> onSeek((fraction * progress.durationMs).toLong()) }
    // The gesture outlives a new position report, so it calls through to the current state and duration.
    val choose by rememberUpdatedState<(Float) -> Unit> { chosen = it }
    val seek by rememberUpdatedState(seekTo)
    val description = stringResource(R.string.media_card_progress)
    val positionText =
        stringResource(
            R.string.media_card_progress_position,
            formatMediaTime(progress.positionMs),
            formatMediaTime(progress.durationMs),
        )
    val color = LocalContentColor.current
    val seekable = progress.seekable && progress.durationMs > 0L
    Box(
        modifier = modifier
            .height(Sizes.MinTouchTarget)
            .then(if (seekable) Modifier.seekInput(onChoose = { choose(it) }, onSeek = { seek(it) }) else Modifier)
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
        val reportedFraction = progress.copy(positionMs = position).fraction
        val drawnFraction by animateFloatAsState(
            targetValue = chosen ?: reportedFraction,
            animationSpec = if (chosen != null) {
                snap()
            } else {
                MaterialTheme.motionScheme.defaultSpatialSpec()
            },
            label = "mediaProgressFraction",
        )
        WavyProgressBar(
            progress = { drawnFraction.coerceIn(0f, 1f) },
            waving = playing && chosen == null,
            color = color,
            trackColor = color.copy(alpha = PROGRESS_TRACK_ALPHA),
            modifier = Modifier.fillMaxWidth().height(Sizes.MediaProgressHeight),
        )
    }
}

/** A tap or a horizontal drag picks a point along the line; the row is always laid out left to right. */
private fun Modifier.seekInput(onChoose: (Float) -> Unit, onSeek: (Float) -> Unit): Modifier =
    pointerInput(Unit) {
        detectTapGestures { offset ->
            val fraction = (offset.x / size.width).coerceIn(0f, 1f)
            onChoose(fraction)
            onSeek(fraction)
        }
    }.pointerInput(Unit) {
        var fraction = 0f
        detectHorizontalDragGestures(
            onDragStart = { offset ->
                fraction = (offset.x / size.width).coerceIn(0f, 1f)
                onChoose(fraction)
            },
            onDragEnd = { onSeek(fraction) },
        ) { change, _ ->
            // Consumed here, so the drag moves the track rather than swiping the card away.
            change.consume()
            fraction = (change.position.x / size.width).coerceIn(0f, 1f)
            onChoose(fraction)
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

@Composable
internal fun MediaOverflowMenu(onHide: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val moreLabel = stringResource(R.string.media_card_more_actions)
    val hideLabel = stringResource(R.string.media_card_hide)
    Box {
        IconButton(
            onClick = { expanded = true },
            modifier = Modifier.size(Sizes.MinTouchTarget),
        ) {
            Icon(
                painter = painterResource(R.drawable.mediacard_ic_more),
                contentDescription = moreLabel,
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(hideLabel) },
                onClick = {
                    expanded = false
                    onHide()
                },
            )
        }
    }
}
