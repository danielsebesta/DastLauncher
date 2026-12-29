package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import kotlinx.coroutines.delay
import java.util.Locale

private const val TICK_MS = 1_000L
private const val TRACK_EMPHASIS = 0.25f
private const val MILLIS_PER_SECOND = 1_000L
private const val SECONDS_PER_MINUTE = 60L
private const val SECONDS_PER_HOUR = 3_600L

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

@Composable
internal fun MediaProgressHairline(
    progress: MediaCardProgress,
    playing: Boolean,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val position = rememberLivePosition(progress, playing)
    var picked by remember(progress) { mutableStateOf<Float?>(null) }
    val seek = rememberUpdatedState { fraction: Float -> onSeek((fraction * progress.durationMs).toLong()) }
    val description = stringResource(R.string.media_card_progress)
    val positionText = stringResource(
        R.string.media_card_progress_position,
        formatMediaTime(progress.positionMs),
        formatMediaTime(progress.durationMs),
    )
    val scheme = MaterialTheme.colorScheme
    val track = lerp(scheme.secondaryContainer, scheme.onSecondaryContainer, TRACK_EMPHASIS)
    val fill = scheme.primary
    val touch = if (progress.seekable) {
        Modifier
            .height(Sizes.MediaSeekTouch)
            .seekGestures(onPick = { picked = it }, onSeek = { seek.value(it) })
    } else {
        Modifier
    }
    Box(modifier.fillMaxWidth().then(touch), contentAlignment = Alignment.BottomCenter) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(Sizes.MediaProgressHairline)
                .semantics {
                    contentDescription = description
                    stateDescription = positionText
                    progressBarRangeInfo = ProgressBarRangeInfo(progress.fraction, 0f..1f)
                    if (progress.seekable) {
                        setProgress { target ->
                            seek.value(target.coerceIn(0f, 1f))
                            true
                        }
                    }
                }
                .drawBehind {
                    val radius = CornerRadius(size.height / 2f)
                    val fraction = picked ?: progress.copy(positionMs = position.value).fraction
                    drawRoundRect(color = track, cornerRadius = radius)
                    drawRoundRect(color = fill, size = Size(size.width * fraction, size.height), cornerRadius = radius)
                },
        )
    }
}

private fun Modifier.seekGestures(onPick: (Float?) -> Unit, onSeek: (Float) -> Unit): Modifier = this
    .pointerInput(Unit) {
        detectTapGestures { offset ->
            val fraction = (offset.x / size.width).coerceIn(0f, 1f)
            onPick(fraction)
            onSeek(fraction)
        }
    }
    .pointerInput(Unit) {
        var fraction = 0f
        detectHorizontalDragGestures(
            onDragStart = { fraction = (it.x / size.width).coerceIn(0f, 1f) },
            onDragEnd = { onSeek(fraction) },
            onDragCancel = { onPick(null) },
        ) { change, _ ->
            change.consume()
            fraction = (change.position.x / size.width).coerceIn(0f, 1f)
            onPick(fraction)
        }
    }

@Composable
private fun rememberLivePosition(progress: MediaCardProgress, playing: Boolean): State<Long> {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    return produceState(progress.positionMs, progress, playing, lifecycle) {
        value = progress.positionMs
        if (!playing || progress.durationMs <= 0L) return@produceState
        val start = withInfiniteAnimationFrameMillis { it }
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                withInfiniteAnimationFrameMillis { now ->
                    value = (progress.positionMs + now - start).coerceAtMost(progress.durationMs)
                }
                delay(TICK_MS)
            }
        }
    }
}
