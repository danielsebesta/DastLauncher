package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.data.media.MediaPlaybackRepository
import dev.sebesta.dastlauncher.feature.mediacard.MediaCardEvent

/** Routes a [MediaCardEvent] from the card to the playback repository (spec 2.6 rule 27). */
internal fun MediaPlaybackRepository.onCardEvent(action: MediaCardEvent) {
    when (action) {
        MediaCardEvent.Previous -> previous()
        MediaCardEvent.PlayPause -> playPause()
        MediaCardEvent.Next -> next()
        MediaCardEvent.Stop -> stop()
        is MediaCardEvent.SeekTo -> seekTo(action.positionMs)
        MediaCardEvent.Dismiss -> dismissCard()
        MediaCardEvent.Hide -> hideCard()
        MediaCardEvent.Show -> showCard()
        MediaCardEvent.OpenSession -> openSession()
        MediaCardEvent.StepSession -> stepSession()
    }
}
