package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import kotlinx.coroutines.delay
import java.util.Locale

private const val TICK_MS = 1_000L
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
    modifier: Modifier = Modifier,
) {
    val position = rememberLivePosition(progress, playing)
    val description = stringResource(R.string.media_card_progress)
    val positionText = stringResource(
        R.string.media_card_progress_position,
        formatMediaTime(progress.positionMs),
        formatMediaTime(progress.durationMs),
    )
    val track = MaterialTheme.colorScheme.secondaryContainer
    val fill = MaterialTheme.colorScheme.primary
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(Sizes.MediaProgressHairline)
            .semantics {
                contentDescription = description
                stateDescription = positionText
                progressBarRangeInfo = ProgressBarRangeInfo(progress.fraction, 0f..1f)
            }
            .drawBehind {
                val radius = CornerRadius(size.height / 2f)
                val fraction = progress.copy(positionMs = position.value).fraction
                drawRoundRect(color = track, cornerRadius = radius)
                drawRoundRect(color = fill, size = Size(size.width * fraction, size.height), cornerRadius = radius)
            },
    )
}

@Composable
private fun rememberLivePosition(progress: MediaCardProgress, playing: Boolean): State<Long> =
    produceState(progress.positionMs, progress, playing) {
        value = progress.positionMs
        if (!playing || progress.durationMs <= 0L) return@produceState
        val start = withInfiniteAnimationFrameMillis { it }
        while (true) {
            delay(TICK_MS)
            withInfiniteAnimationFrameMillis { now ->
                value = (progress.positionMs + now - start).coerceAtMost(progress.durationMs)
            }
        }
    }
