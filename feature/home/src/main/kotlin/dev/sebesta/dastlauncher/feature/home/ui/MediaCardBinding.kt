package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
import dev.sebesta.dastlauncher.feature.home.HomeMediaCard
import dev.sebesta.dastlauncher.feature.mediacard.MediaCardProgress
import dev.sebesta.dastlauncher.feature.mediacard.MediaCardState
import dev.sebesta.dastlauncher.feature.mediacard.MediaCardTransport

@Composable
internal fun HomeMediaCard.toCardState(): MediaCardState {
    val content = this.content
    val transport = content.transport
    val artwork = content.artwork
    val albumArt = remember(artwork) { artwork?.asImageBitmap() }
    return MediaCardState(
        motion = motion,
        title = content.title,
        artist = content.artist,
        showAlbumArt = true,
        albumArt = albumArt,
        progress = MediaCardProgress(
            positionMs = content.positionMs,
            durationMs = content.durationMs,
            seekable = transport.seekEnabled && content.durationMs > 0,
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
        sessionAppLabel = content.appLabel,
    )
}
