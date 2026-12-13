package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.ProfileRef

internal class MediaMemory(
    settings: MediaSettings,
) {
    var settings: MediaSettings = settings

    private val sessions = linkedMapOf<String, MediaRecord>()
    private val unavailableProfileIds = mutableSetOf<String>()

    fun upsert(session: IncomingMediaSession, nowMillis: Long) {
        if (session.profile.id in unavailableProfileIds || session.phase.hasEnded()) {
            sessions.remove(session.id)
            return
        }
        val previous = sessions[session.id]
        val trackKey = session.track.trackKey.ifBlank { session.track.title }
        sessions[session.id] = MediaRecord(
            id = session.id,
            packageName = session.packageName,
            profile = session.profile,
            playback = MediaPlayback(
                phase = session.phase,
                listOrder = session.listOrder,
                pausedAtMillis = pausedAt(previous, session.phase, nowMillis),
            ),
            track = StoredTrack(
                title = session.track.title,
                artist = session.track.artist,
                trackKey = trackKey,
                artwork = session.track.artwork.retainingLocalOnly(),
            ),
            hidden = hiddenAfter(previous, session.phase, trackKey),
        )
    }

    fun clear(sessionId: String) {
        sessions.remove(sessionId)
    }

    fun hide(sessionId: String) {
        val current = sessions[sessionId] ?: return
        sessions[sessionId] = current.copy(hidden = true)
    }

    fun setProfileAvailable(profileId: String, available: Boolean) {
        if (available) {
            unavailableProfileIds.remove(profileId)
            return
        }
        unavailableProfileIds.add(profileId)
        val stale = sessions.filterValues { it.profile.id == profileId }.keys.toList()
        stale.forEach(sessions::remove)
    }

    fun clearAll() {
        sessions.clear()
    }

    fun view(): MediaView = MediaView(records = sessions.values.toList(), settings = settings)
}

internal data class MediaRecord(
    val id: String,
    val packageName: String,
    val profile: ProfileRef,
    val playback: MediaPlayback,
    val track: StoredTrack,
    val hidden: Boolean,
)

internal data class MediaPlayback(
    val phase: PlaybackPhase,
    val listOrder: Int,
    val pausedAtMillis: Long?,
)

internal data class StoredTrack(
    val title: String,
    val artist: String,
    val trackKey: String,
    val artwork: ResolvedArtwork,
)

internal data class MediaView(
    val records: List<MediaRecord>,
    val settings: MediaSettings,
)

private fun pausedAt(previous: MediaRecord?, phase: PlaybackPhase, nowMillis: Long): Long? = when {
    phase != PlaybackPhase.PAUSED -> null
    previous?.playback?.phase == PlaybackPhase.PAUSED -> previous.playback.pausedAtMillis ?: nowMillis
    else -> nowMillis
}

/** A hidden session stays hidden until playback moves to a different track. */
private fun hiddenAfter(previous: MediaRecord?, phase: PlaybackPhase, trackKey: String): Boolean {
    if (previous == null || !previous.hidden) return false
    val newPlayingTrack = phase == PlaybackPhase.PLAYING && trackKey != previous.track.trackKey
    return !newPlayingTrack
}
