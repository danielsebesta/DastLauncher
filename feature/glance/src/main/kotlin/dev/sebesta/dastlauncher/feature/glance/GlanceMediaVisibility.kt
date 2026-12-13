package dev.sebesta.dastlauncher.feature.glance

import kotlinx.coroutines.flow.Flow

/**
 * Whether the media card is on screen, and the header's way to hide or bring it back.
 *
 * [hideCard] and [showCard] mirror the media card's own Hide and Show actions: neither pauses playback, and
 * hiding lasts only until the next track (the data layer's rule), so this port keeps no state of its own.
 */
internal interface GlanceMediaVisibility {
    /** True while a media card is showing. */
    val isCardShown: Flow<Boolean>

    /** Hides the card for the current track without pausing playback. */
    fun hideCard()

    /** Brings a card hidden with [hideCard] back, without starting or stopping playback. */
    fun showCard()
}
