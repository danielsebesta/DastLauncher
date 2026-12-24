package dev.sebesta.dastlauncher.data.media

import android.app.PendingIntent
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.PlaybackState
import dev.sebesta.dastlauncher.core.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.Instant

@RunWith(RobolectricTestRunner::class)
class DismissedVideoTest {
    private val tracker = SessionTracker(clock = { Instant.parse("2026-01-01T12:00:00Z") })

    @Test
    fun `a dismissed video stays hidden while its player reports the same video again`() {
        val session = VideoSession("first")
        show(session)
        dismiss()

        listOf(
            PlaybackState.STATE_PAUSED,
            PlaybackState.STATE_BUFFERING,
            PlaybackState.STATE_PLAYING,
            PlaybackState.STATE_PAUSED,
        ).forEach { state ->
            session.emitPlayback(state)
            assertHidden()
            session.emitMetadata(video("Clip", "Channel"))
            assertHidden()
        }
    }

    @Test
    fun `every look at the same session keeps it hidden and listens once`() {
        val session = VideoSession("first")
        show(session)
        dismiss()
        session.emitPlayback(PlaybackState.STATE_PAUSED)

        repeat(4) {
            show(session.seenAgain())
            assertHidden()
            assertEquals(1, tracker.values().size)
        }

        assertEquals(1, session.callbacks.size)
        show()
        tracker.clear()
        assertTrue(session.callbacks.isEmpty())
    }

    @Test
    fun `a paused session that is replaced leaves no second card behind`() {
        val session = VideoSession("first")
        show(session)
        dismiss()
        session.emitPlayback(PlaybackState.STATE_PAUSED)

        listOf("second", "third", "fourth").forEach { key ->
            show(VideoSession(key, PlaybackState.STATE_PAUSED))
            assertHidden()
            assertEquals(1, tracker.values().size)
        }
    }

    @Test
    fun `another video brings the card back`() {
        val session = VideoSession("first")
        show(session)
        dismiss()
        session.emitPlayback(PlaybackState.STATE_PAUSED)

        session.emitMetadata(video("Another clip", "Channel"))
        assertHidden()
        session.emitPlayback(PlaybackState.STATE_PLAYING)

        assertFalse(tracker.values().single().locallyHidden)
    }

    @Test
    fun `the same video in a new session returns once it plays`() {
        val session = VideoSession("first")
        show(session)
        dismiss()
        session.emitPlayback(PlaybackState.STATE_PAUSED)
        val next = VideoSession("second", PlaybackState.STATE_PAUSED)
        show(next)
        assertHidden()

        next.emitPlayback(PlaybackState.STATE_PLAYING)

        assertFalse(tracker.values().single().locallyHidden)
    }

    @Test
    fun `a session replaced while the pause is still on its way stays hidden`() {
        show(VideoSession("first"))
        dismiss()

        show(VideoSession("second"))

        assertHidden()
    }

    @Test
    fun `a media id decides before the title does`() {
        val session = VideoSession("first", metadata = video("Clip", "Channel", mediaId = "one"))
        show(session)
        dismiss()

        session.emitMetadata(video("Clip in another language", "Channel", mediaId = "one"))
        assertHidden()

        session.emitMetadata(video("Clip", "Channel", mediaId = "two"))
        assertFalse(tracker.values().single().locallyHidden)
    }

    @Test
    fun `details that are missing for a moment are not another video`() {
        val session = VideoSession("first")
        show(session)
        dismiss()

        session.emitMetadata(video("", ""))
        assertHidden()
        session.emitMetadata(video("Clip", ""))
        assertHidden()
    }

    private fun show(vararg sessions: SessionController) = tracker.sync(sessions.toList()) { ProfileKind.Personal }

    private fun dismiss() = tracker.put(tracker.values().single().hiddenByUser())

    private fun assertHidden() = assertTrue(tracker.values().all { it.locallyHidden })

    private class VideoSession(
        override val key: String,
        private var state: Int = PlaybackState.STATE_PLAYING,
        private var metadata: MediaMetadata = video("Clip", "Channel"),
        val callbacks: MutableList<MediaController.Callback> = mutableListOf(),
    ) : SessionController {
        override val packageName = "video.app"

        private val own = mutableListOf<MediaController.Callback>()

        fun seenAgain() = VideoSession(key, state, metadata, callbacks)

        fun emitPlayback(next: Int) {
            state = next
            callbacks.toList().forEach { it.onPlaybackStateChanged(playbackState()) }
        }

        fun emitMetadata(next: MediaMetadata) {
            metadata = next
            callbacks.toList().forEach { it.onMetadataChanged(next) }
        }

        override fun playbackState(): PlaybackState = PlaybackState.Builder().setState(state, 0L, 1f).build()

        override fun metadata(): MediaMetadata = metadata

        override fun transportControls(): SessionTransport = error("not used")

        override fun sessionActivity(): PendingIntent? = null

        override fun addCallback(callback: MediaController.Callback) {
            own += callback
            callbacks += callback
        }

        override fun removeCallback(callback: MediaController.Callback) {
            if (own.remove(callback)) callbacks -= callback
        }
    }
}

private fun video(title: String, artist: String, mediaId: String? = null): MediaMetadata = MediaMetadata.Builder()
    .putString(MediaMetadata.METADATA_KEY_TITLE, title)
    .putString(MediaMetadata.METADATA_KEY_ARTIST, artist)
    .putString(MediaMetadata.METADATA_KEY_MEDIA_ID, mediaId)
    .build()
