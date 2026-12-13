package dev.sebesta.dastlauncher.data.media

import dev.sebesta.dastlauncher.core.model.ProfileKind
import org.junit.Assert.assertFalse
import org.junit.Test

/**
 * Notifications spec rule 36: a media session's track and app print a type name and lengths, never the content, so
 * nothing of it reaches a log line, an exception message or a test-failure message.
 */
class MediaContentTextTest {
    @Test
    fun mediaTrackIdentityPrintsNoTitleOrArtist() {
        val track = MediaTrackIdentity(mediaId = SENTINEL, title = SENTINEL, artist = SENTINEL)

        assertFalse(track.toString().contains(SENTINEL))
    }

    @Test
    fun mediaSessionSnapshotPrintsNoTrackOrPackage() {
        val session = MediaSessionSnapshot(
            packageName = "com.$SENTINEL",
            key = "key",
            profileKind = ProfileKind.Private,
            listOrder = 0,
            playbackState = MediaPlaybackState.Playing,
            transportActions = MediaTransportActions(),
            track = MediaTrackIdentity(mediaId = SENTINEL, title = SENTINEL, artist = SENTINEL),
            durationMs = 0L,
        )

        assertFalse(session.toString().contains(SENTINEL))
    }

    private companion object {
        const val SENTINEL = "SENTINEL-LEAK"
    }
}
