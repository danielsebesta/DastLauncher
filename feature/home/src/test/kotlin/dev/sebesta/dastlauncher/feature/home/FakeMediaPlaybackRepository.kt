package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.data.media.MediaCardContent
import dev.sebesta.dastlauncher.data.media.MediaPlaybackRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeMediaPlaybackRepository : MediaPlaybackRepository {
    val cardFlow = MutableStateFlow<MediaCardContent?>(null)
    override val card: StateFlow<MediaCardContent?> = cardFlow
    val commands = mutableListOf<String>()
    var refreshCount = 0

    override fun refresh() {
        refreshCount++
    }

    override fun previous() {
        commands += "previous"
    }

    override fun playPause() {
        commands += "playPause"
    }

    override fun next() {
        commands += "next"
    }

    override fun stop() {
        commands += "stop"
    }

    override fun seekTo(positionMs: Long) {
        commands += "seekTo $positionMs"
    }

    override fun dismissCard() {
        commands += "dismissCard"
    }

    override fun hideCard() {
        commands += "hideCard"
    }

    override fun showCard() {
        commands += "showCard"
    }

    override fun openSession(sourceBounds: SourceBounds?) {
        commands += "openSession"
    }
}
