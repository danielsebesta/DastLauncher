package dev.sebesta.dastlauncher.feature.mediacard.preview

import dev.sebesta.dastlauncher.feature.mediacard.MediaCardProgress
import dev.sebesta.dastlauncher.feature.mediacard.MediaCardState
import dev.sebesta.dastlauncher.feature.mediacard.MediaCardTransport

internal object MediaCardPreviewData {
    private val transport =
        MediaCardTransport(
            showPrevious = true,
            previousEnabled = true,
            playPauseEnabled = true,
            isPlaying = true,
            showNext = true,
            nextEnabled = true,
            showStop = false,
            stopEnabled = false,
        )

    val playing =
        MediaCardState(
            title = "Midnight City",
            artist = "M83",
            showAlbumArt = true,
            albumArt = null,
            progress = MediaCardProgress(positionMs = 95_000, durationMs = 240_000),
            transport = transport,
            sessionAppLabel = "Music",
        )
}
