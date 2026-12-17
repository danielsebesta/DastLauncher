package dev.sebesta.dastlauncher.data.media

import kotlinx.coroutines.flow.StateFlow

/**
 * The active media sessions and the card Home should draw for them (spec 2.6). Everything lives in memory; nothing
 * about playback is ever persisted.
 */
interface MediaPlaybackRepository {
    /** The card to show, or null when no session qualifies. */
    val card: StateFlow<MediaCardContent?>

    /** Re-reads the active sessions; call it when home returns to the foreground. */
    fun refresh()

    /** Transport commands act on the session the card currently shows. */
    fun previous()

    fun playPause()

    fun next()

    fun stop()

    /** Moves the visible session to [positionMs]; ignored when that session cannot seek. */
    fun seekTo(positionMs: Long)

    /** Hides the card for the visible session without pausing playback (spec 2.6 rule 28). */
    fun hideCard()

    /** Pauses and stops the visible session and hides its card: the swipe that sends the music away. */
    fun dismissCard()

    /** Shows the card again after [hideCard], for the session playing now (parity M2 header toggle). */
    fun showCard()

    /** Opens the playing app, through its session activity or its launcher entry as a fallback. */
    fun openSession()

    /** Steps the card to the next qualifying session when the switcher is shown. */
    fun stepSession()
}
