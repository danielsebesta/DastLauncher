package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.data.media.MediaPlaybackRepository
import dev.sebesta.dastlauncher.feature.mediacard.MediaCardEvent

internal fun MediaPlaybackRepository.onCardEvent(action: MediaCardEvent, bounds: SourceBounds? = null) {
    when (action) {
        MediaCardEvent.Previous -> previous()
        MediaCardEvent.PlayPause -> playPause()
        MediaCardEvent.Next -> next()
        MediaCardEvent.Stop -> stop()
        is MediaCardEvent.SeekTo -> seekTo(action.positionMs)
        MediaCardEvent.Dismiss -> dismissCard()
        MediaCardEvent.Show -> showCard()
        MediaCardEvent.OpenSession -> openSession(bounds)
    }
}
