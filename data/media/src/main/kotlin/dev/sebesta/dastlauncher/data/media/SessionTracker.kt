package dev.sebesta.dastlauncher.data.media

import android.media.session.MediaController
import dev.sebesta.dastlauncher.core.model.ProfileKind
import java.time.Duration
import java.time.Instant

/**
 * The in-memory set of active sessions and their per-session controller callbacks. All access happens on the main
 * thread; nothing here is persisted (spec 2.6, 2.8).
 */
internal class SessionTracker(
    private val clock: () -> Instant,
    private val pausedDuration: () -> Duration? = { MediaCardSelector.pausedVisibleDuration },
) {
    private val sessions = LinkedHashMap<String, SessionState>()
    private val callbacks = mutableMapOf<String, MediaController.Callback>()

    /** Runs after a session re-reads its state; the repository recomputes the card there. */
    var onChanged: (() -> Unit)? = null

    /** Replaces the tracked set with [controllers], keeping hide and paused-since state by key or package. */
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

    /**
     * A player that drops its session while paused would take the card with it, so a paused session stays for the
     * keep window (spec 2.6 rule 29); a play on the card still reaches its controller. A playing or stopped session
     * that leaves goes at once, so Stop keeps hiding the card.
     */
    private fun releaseOrKeepPaused(key: String) {
        val last = sessions[key] ?: return
        // A player may drop its session in the same breath as the pause, before the callback ran: read it once more.
        val reread = readSession(last, last.controller, last.listOrder, last.profileKind)
        val paused = listOf(reread, last).firstOrNull { it.pausedAt != null }
        val pausedAt = paused?.pausedAt
        val duration = pausedDuration()
        val keep =
            pausedAt != null && (duration == null || clock().isBefore(pausedAt.plus(duration)))
        if (keep) sessions[key] = paused.copy(playbackState = MediaPlaybackState.Paused) else remove(key)
    }

    /** Re-reads one session after its controller reported a change, then notifies [onChanged]. */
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
            track = SessionFields.trackOf(metadata, title, artist),
            title = title.orEmpty(),
            artist = artist.orEmpty(),
            durationMs = SessionFields.durationMsOf(metadata),
            positionMs = SessionFields.positionMsOf(playback, state),
            seekable = SessionFields.seekable(playback),
            artwork = SessionFields.artworkOf(metadata),
            pausedAt = pausedAt,
            locallyHidden = previous?.locallyHidden ?: false,
            hiddenTrack = previous?.hiddenTrack,
        )
    }

    private fun sessionCallback(key: String) = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: android.media.session.PlaybackState?) = changed(key)

        override fun onMetadataChanged(metadata: android.media.MediaMetadata?) = changed(key)
    }
}
