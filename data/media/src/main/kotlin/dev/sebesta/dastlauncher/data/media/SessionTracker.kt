package dev.sebesta.dastlauncher.data.media

import android.media.session.MediaController
import dev.sebesta.dastlauncher.core.model.ProfileKind
import java.time.Duration
import java.time.Instant

internal class SessionTracker(
    private val clock: () -> Instant,
    private val pausedDuration: () -> Duration? = { MediaCardSelector.pausedVisibleDuration },
) {
    private val sessions = LinkedHashMap<String, SessionState>()
    private val callbacks = mutableMapOf<String, MediaController.Callback>()

    var onChanged: (() -> Unit)? = null

    fun sync(
        controllers: List<SessionController>,
        profileKindOf: (String) -> ProfileKind,
    ) {
        val previous = sessions.values.toList()
        val seen = mutableSetOf<String>()
        controllers.forEachIndexed { order, controller ->
            val carried = previous.firstOrNull { it.key == controller.key }
                ?: previous.singleOrNull { it.controller.packageName == controller.packageName }
            sessions[controller.key] = readSession(carried, controller, order, profileKindOf(controller.packageName))
            seen += controller.key
            if (controller.key !in callbacks) {
                val callback = sessionCallback(controller.key)
                callbacks[controller.key] = callback
                controller.addCallback(callback)
            }
        }
        (sessions.keys - seen).forEach(::releaseOrKeepPaused)
    }

    private fun releaseOrKeepPaused(key: String) {
        val last = sessions[key] ?: return
        val reread = readSession(last, last.controller, last.listOrder, last.profileKind)
        val paused = listOf(reread, last).firstOrNull { it.pausedAt != null }
        val pausedAt = paused?.pausedAt
        val duration = pausedDuration()
        val keep =
            pausedAt != null && (duration == null || clock().isBefore(pausedAt.plus(duration)))
        if (keep) sessions[key] = paused.copy(playbackState = MediaPlaybackState.Paused) else remove(key)
    }

    fun changed(key: String) {
        val state = sessions[key] ?: return
        sessions[key] = readSession(state, state.controller, state.listOrder, state.profileKind)
        onChanged?.invoke()
    }

    fun remove(key: String) {
        sessions.remove(key)?.controller?.let { controller ->
            callbacks.remove(key)?.let(controller::removeCallback)
        }
    }

    fun clear() {
        sessions.keys.toList().forEach(::remove)
    }

    fun put(state: SessionState) {
        sessions[state.key] = state
    }

    operator fun get(key: String): SessionState? = sessions[key]

    fun values(): Collection<SessionState> = sessions.values

    fun keys(): Set<String> = sessions.keys

    private fun readSession(
        previous: SessionState?,
        controller: SessionController,
        listOrder: Int,
        profileKind: ProfileKind,
    ): SessionState {
        val playback = controller.playbackState()
        val state = SessionFields.playbackStateOf(playback)
        val metadata = controller.metadata()
        val title = SessionFields.titleOf(metadata)
        val artist = SessionFields.artistOf(metadata)
        val track = SessionFields.trackOf(metadata, title, artist)
        val hiding = CardHiding.after(previous, state, track)
        val pausedAt =
            if (state == MediaPlaybackState.Paused) {
                previous?.pausedAt ?: clock()
            } else {
                null
            }
        return SessionState(
            key = controller.key,
            controller = controller,
            listOrder = listOrder,
            profileKind = profileKind,
            playbackState = state,
            transportActions = SessionFields.actionsOf(playback),
            track = track,
            title = title.orEmpty(),
            artist = artist.orEmpty(),
            durationMs = SessionFields.durationMsOf(metadata),
            positionMs = SessionFields.positionMsOf(playback, state),
            artwork = SessionFields.artworkOf(metadata),
            pausedAt = pausedAt,
            locallyHidden = hiding.hidden,
            hiddenTrack = hiding.track,
            pausedSinceHidden = hiding.pausedSinceHidden,
        )
    }

    private fun sessionCallback(key: String) = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: android.media.session.PlaybackState?) = changed(key)

        override fun onMetadataChanged(metadata: android.media.MediaMetadata?) = changed(key)
    }
}
