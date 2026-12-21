package dev.sebesta.dastlauncher.data.media

import kotlinx.coroutines.flow.StateFlow

interface MediaPlaybackRepository {
    val card: StateFlow<MediaCardContent?>

    fun refresh()

    fun previous()

    fun playPause()

    fun next()

    fun stop()

    fun hideCard()

    fun dismissCard()

    fun showCard()

    fun openSession()
}
