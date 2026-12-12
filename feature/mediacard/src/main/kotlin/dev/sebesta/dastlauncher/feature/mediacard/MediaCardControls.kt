package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ButtonGroupScope
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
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

@Composable
internal fun MediaProgressBar(progress: MediaCardProgress) {
    val description = stringResource(R.string.media_card_progress)
    val positionText =
        stringResource(
            R.string.media_card_progress_position,
            formatMediaTime(progress.positionMs),
            formatMediaTime(progress.durationMs),
        )
    val onWallpaperColors = DastTheme.onWallpaperColors
    LinearProgressIndicator(
        progress = { progress.fraction },
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = description
                stateDescription = positionText
                progressBarRangeInfo = ProgressBarRangeInfo(progress.fraction, 0f..1f)
            },
        color = onWallpaperColors.onWallpaper,
        trackColor = onWallpaperColors.onWallpaper.copy(alpha = PROGRESS_TRACK_ALPHA),
    )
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun TransportButtonGroup(
    transport: MediaCardTransport,
    onEvent: (MediaCardEvent) -> Unit,
) {
    val previousLabel = stringResource(R.string.media_card_previous)
    val nextLabel = stringResource(R.string.media_card_next)
    val stopLabel = stringResource(R.string.media_card_stop)
    val playPauseLabel =
        stringResource(if (transport.isPlaying) R.string.media_card_pause else R.string.media_card_play)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        ButtonGroup(
            overflowIndicator = { menuState ->
                ButtonGroupDefaults.OverflowIndicator(menuState = menuState)
            },
        ) {
            if (transport.showPrevious) {
                transportCustomItem(
                    onClick = { onEvent(MediaCardEvent.Previous) },
                    enabled = transport.previousEnabled,
                    icon = R.drawable.mediacard_ic_skip_previous,
                    label = previousLabel,
                )
            }
            transportCustomItem(
                onClick = { onEvent(MediaCardEvent.PlayPause) },
                enabled = transport.playPauseEnabled,
                icon = if (transport.isPlaying) R.drawable.mediacard_ic_pause else R.drawable.mediacard_ic_play,
                label = playPauseLabel,
            )
            if (transport.showNext) {
                transportCustomItem(
                    onClick = { onEvent(MediaCardEvent.Next) },
                    enabled = transport.nextEnabled,
                    icon = R.drawable.mediacard_ic_skip_next,
                    label = nextLabel,
                )
            }
            if (transport.showStop) {
                transportCustomItem(
                    onClick = { onEvent(MediaCardEvent.Stop) },
                    enabled = transport.stopEnabled,
                    icon = R.drawable.mediacard_ic_stop,
                    label = stopLabel,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun ButtonGroupScope.transportCustomItem(
    onClick: () -> Unit,
    enabled: Boolean,
    icon: Int,
    label: String,
) {
    customItem(
        buttonGroupContent = {
            FilledIconButton(
                onClick = onClick,
                enabled = enabled,
                modifier = Modifier
                    .size(Sizes.MinTouchTarget)
                    .semantics {
                        contentDescription = label
                        role = Role.Button
                    },
            ) {
                Icon(painter = painterResource(icon), contentDescription = null)
            }
        },
        menuContent = {
            DropdownMenuItem(
                text = { Text(label) },
                onClick = onClick,
                enabled = enabled,
            )
        },
    )
}
