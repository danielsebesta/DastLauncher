package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.data.media.MediaCardContent
import dev.sebesta.dastlauncher.data.media.MediaPlaybackRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Keeps the media card in memory and records every command home asks for. */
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

    override fun seekTo(positionMs: Long) {
        commands += "seek $positionMs"
    }

    override fun stop() {
        commands += "stop"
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

    override fun openSession() {
        commands += "openSession"
    }

    override fun stepSession() {
        commands += "stepSession"
    }
}
