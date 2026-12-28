package dev.sebesta.dastlauncher.data.media

import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.PlaybackState
import android.os.SystemClock

internal object SessionFields {
    fun playbackStateOf(playback: PlaybackState?): MediaPlaybackState =
        when (playback?.state) {
            PlaybackState.STATE_STOPPED -> MediaPlaybackState.Stopped

            PlaybackState.STATE_PAUSED -> MediaPlaybackState.Paused

            PlaybackState.STATE_PLAYING -> MediaPlaybackState.Playing

            PlaybackState.STATE_BUFFERING,
            PlaybackState.STATE_CONNECTING,
            -> MediaPlaybackState.Buffering

            PlaybackState.STATE_FAST_FORWARDING,
            PlaybackState.STATE_REWINDING,
            -> MediaPlaybackState.Playing

            PlaybackState.STATE_ERROR -> MediaPlaybackState.Error

            else -> MediaPlaybackState.None
        }

    fun actionsOf(playback: PlaybackState?): MediaTransportActions {
        val actions = playback?.actions ?: 0L
        return MediaTransportActions(
            supportsSkipToPrevious = actions has PlaybackState.ACTION_SKIP_TO_PREVIOUS,
            supportsSkipToNext = actions has PlaybackState.ACTION_SKIP_TO_NEXT,
            supportsPlay = actions has PlaybackState.ACTION_PLAY,
            supportsPause = actions has PlaybackState.ACTION_PAUSE,
            supportsPlayPause = actions has PlaybackState.ACTION_PLAY_PAUSE,
            supportsStop = actions has PlaybackState.ACTION_STOP,
            supportsSeek = actions has PlaybackState.ACTION_SEEK_TO,
        )
    }

    fun positionMsOf(playback: PlaybackState?, state: MediaPlaybackState): Long {
        val base = playback?.position ?: 0L
        val moving = state == MediaPlaybackState.Playing || state == MediaPlaybackState.Buffering
        if (!moving || playback == null) return base.coerceAtLeast(0L)
        val elapsed = SystemClock.elapsedRealtime() - playback.lastPositionUpdateTime
        return (base + elapsed.coerceAtLeast(0L)).coerceAtLeast(0L)
    }

    fun titleOf(metadata: MediaMetadata?): String? =
        metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)

    fun artistOf(metadata: MediaMetadata?): String? =
        metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_AUTHOR)

    fun durationMsOf(metadata: MediaMetadata?): Long =
        metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.coerceAtLeast(0L) ?: 0L

    fun trackOf(metadata: MediaMetadata?, title: String?, artist: String?): MediaTrackIdentity =
        MediaTrackIdentity(
            mediaId = metadata?.getString(MediaMetadata.METADATA_KEY_MEDIA_ID).orNullIfBlank(),
            title = title.orNullIfBlank(),
            artist = artist.orNullIfBlank(),
        )

    private fun String?.orNullIfBlank(): String? = takeUnless { it.isNullOrBlank() }

    fun artworkOf(metadata: MediaMetadata?): Bitmap? =
        metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)

    private infix fun Long.has(flag: Long): Boolean = (this and flag) == flag
}
