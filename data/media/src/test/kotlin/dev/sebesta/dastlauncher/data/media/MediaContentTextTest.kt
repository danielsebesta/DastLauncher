package dev.sebesta.dastlauncher.data.media

import dev.sebesta.dastlauncher.core.model.ProfileKind
import org.junit.Assert.assertFalse
import org.junit.Test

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
