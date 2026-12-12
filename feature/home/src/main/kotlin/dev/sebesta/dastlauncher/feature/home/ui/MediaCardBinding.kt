package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.feature.home.HomeMediaCard
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.mediacard.MediaCardProgress
import dev.sebesta.dastlauncher.feature.mediacard.MediaCardState
import dev.sebesta.dastlauncher.feature.mediacard.MediaCardTransport

/** Maps the data layer's card content onto what `feature:mediacard` draws. */
@Composable
internal fun HomeMediaCard.toCardState(): MediaCardState {
    val content = this.content
    val transport = content.transport
    val switcherLabel =
        content.switcherIndex
            ?.takeIf { content.switcherCount >= 2 }
            ?.let { index ->
                stringResource(R.string.home_media_session_position, index + 1, content.switcherCount)
            }
    return MediaCardState(
        motion = motion,
        title = content.title,
        artist = content.artist,
        showAlbumArt = true,
        albumArt = content.artwork?.asImageBitmap(),
        progress = MediaCardProgress(
            positionMs = content.positionMs,
            durationMs = content.durationMs,
            seekable = content.seekable,
        ),
        transport = MediaCardTransport(
            showPrevious = transport.previousEnabled,
            previousEnabled = transport.previousEnabled,
            playPauseEnabled = transport.playPauseEnabled,
            isPlaying = transport.isPlaying,
            showNext = transport.nextEnabled,
            nextEnabled = transport.nextEnabled,
            showStop = transport.stopIncluded,
            stopEnabled = transport.stopEnabled,
        ),
        sessionSwitcherLabel = switcherLabel,
        sessionAppLabel = content.appLabel,
    )
}
