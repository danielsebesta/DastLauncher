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
    private val hiddenPlayers = mutableMapOf<String, CardHiding>()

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

    private fun changed(key: String, detailsOf: (SessionState) -> TrackDetails) {
        val state = sessions[key] ?: return
        sessions[key] = readSession(state, state.controller, state.listOrder, state.profileKind, detailsOf(state))
        onChanged?.invoke()
    }

    fun remove(key: String) {
        val state = sessions.remove(key) ?: return
        callbacks.remove(key)?.let(state.controller::removeCallback)
        val player = state.controller.packageName
        if (state.locallyHidden) {
            hiddenPlayers[player] = CardHiding.of(state).sessionEnded()
        } else {
            hiddenPlayers.remove(player)
        }
    }

    fun clear() {
        sessions.keys.toList().forEach(::remove)
    }

    fun hide(state: SessionState) {
        val active = state.playbackState == MediaPlaybackState.Playing ||
            state.playbackState == MediaPlaybackState.Buffering
        put(state.copy(locallyHidden = true, hiddenTrack = state.track, pausedSinceHidden = !active))
    }

    fun showHidden() {
        hiddenPlayers.clear()
        val hidden = sessions.values.firstOrNull { it.locallyHidden } ?: return
        put(hidden.copy(locallyHidden = false, hiddenTrack = null, pausedSinceHidden = false))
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
        details: TrackDetails = TrackDetails.from(controller.metadata()),
    ): SessionState {
        val playback = controller.playbackState()
        val state = SessionFields.playbackStateOf(playback)
        val lastHiding = previous?.let(CardHiding::of) ?: hiddenPlayers.remove(controller.packageName)
        val hiding = CardHiding.after(lastHiding, state, details.track)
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
            track = details.track,
            title = details.title,
            artist = details.artist,
            durationMs = details.durationMs,
            positionMs = SessionFields.positionMsOf(playback, state),
            artwork = details.artwork,
            pausedAt = pausedAt,
            locallyHidden = hiding.hidden,
            hiddenTrack = hiding.track,
            pausedSinceHidden = hiding.pausedSinceHidden,
        )
    }

    private fun sessionCallback(key: String) = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: android.media.session.PlaybackState?) =
            changed(key, TrackDetails::kept)

        override fun onMetadataChanged(metadata: android.media.MediaMetadata?) =
            changed(key) { TrackDetails.from(it.controller.metadata()) }
    }
}
