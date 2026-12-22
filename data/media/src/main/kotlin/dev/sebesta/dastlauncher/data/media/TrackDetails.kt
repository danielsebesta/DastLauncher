package dev.sebesta.dastlauncher.data.media

import android.graphics.Bitmap
import android.media.MediaMetadata

internal class TrackDetails(
    val track: MediaTrackIdentity,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val artwork: Bitmap?,
) {
    companion object {
        fun from(metadata: MediaMetadata?): TrackDetails {
            val title = SessionFields.titleOf(metadata)
            val artist = SessionFields.artistOf(metadata)
            return TrackDetails(
                track = SessionFields.trackOf(metadata, title, artist),
                title = title.orEmpty(),
                artist = artist.orEmpty(),
                durationMs = SessionFields.durationMsOf(metadata),
                artwork = SessionFields.artworkOf(metadata)?.let(CardArtwork::of),
            )
        }

        fun kept(state: SessionState): TrackDetails =
            TrackDetails(state.track, state.title, state.artist, state.durationMs, state.artwork)
    }
}
