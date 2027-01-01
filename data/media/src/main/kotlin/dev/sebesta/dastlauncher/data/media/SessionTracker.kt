package dev.sebesta.dastlauncher.data.media

import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.PlaybackState
import dev.sebesta.dastlauncher.core.model.ProfileKind
import java.time.Duration
import java.time.Instant

internal class SessionTracker(
    private val clock: () -> Instant,
    private val pausedDuration: () -> Duration? = { MediaCardSelector.pausedVisibleDuration },
) {
    private val sessions = LinkedHashMap<String, SessionState>()
    private val callbacks = mutableMapOf<String, MediaController.Callback>()
    val hiddenPlayers = HiddenPlayers()
    private val reader = SessionReader(clock, hiddenPlayers)

    var onChanged: (() -> Unit)? = null

    fun sync(
        controllers: List<SessionController>,
        profileKindOf: (String) -> ProfileKind,
    ) {
        val seen = controllers.mapTo(mutableSetOf()) { it.key }
        controllers.forEachIndexed { order, controller ->
            val carried = sessions[controller.key] ?: takeReplaced(controller.packageName, seen)
            val live = carried?.controller?.takeIf { it.key == controller.key } ?: controller
            sessions[live.key] = reader.read(carried, live, order, profileKindOf(live.packageName))
            if (live.key !in callbacks) {
                val callback = sessionCallback(live.key)
                callbacks[live.key] = callback
                live.addCallback(callback)
            }
        }
        (sessions.keys - seen).forEach(::releaseOrKeepPaused)
    }

    private fun takeReplaced(player: String, current: Set<String>): SessionState? {
        val replaced = sessions.values
            .filter { it.controller.packageName == player && it.key !in current }
            .maxByOrNull { it.locallyHidden }
        return replaced
            ?.let { remove(it.key, replaced = true) }
            ?.let { it.copy(hiding = it.hiding.inNewSession()) }
    }

    private fun releaseOrKeepPaused(key: String) {
        val last = sessions[key] ?: return
        val reread = reader.read(last, last.controller, last.listOrder, last.profileKind)
        val paused = listOf(reread, last).firstOrNull { it.pausedAt != null }
        val pausedAt = paused?.pausedAt
        val duration = pausedDuration()
        val keep =
            pausedAt != null && (duration == null || clock().isBefore(pausedAt.plus(duration)))
        if (keep) sessions[key] = paused.copy(playbackState = MediaPlaybackState.Paused) else remove(key)
    }

    private fun changed(key: String, detailsOf: (SessionState) -> TrackDetails) {
        val state = sessions[key] ?: return
        sessions[key] = reader.read(state, state.controller, state.listOrder, state.profileKind, detailsOf(state))
        onChanged?.invoke()
    }

    fun remove(key: String, replaced: Boolean = false): SessionState? {
        val state = sessions.remove(key) ?: return null
        callbacks.remove(key)?.let(state.controller::removeCallback)
        if (!replaced) hiddenPlayers.sessionEnded(state)
        return state
    }

    fun forgetProfiles(unavailable: (ProfileKind) -> Boolean) {
        sessions.values.filter { unavailable(it.profileKind) }.forEach { remove(it.key) }
        hiddenPlayers.forgetProfiles(unavailable)
    }

    fun clear() {
        sessions.keys.toList().forEach { remove(it) }
    }

    fun put(state: SessionState) {
        sessions[state.key] = state
    }

    operator fun get(key: String): SessionState? = sessions[key]

    fun values(): Collection<SessionState> = sessions.values

    private fun sessionCallback(key: String) = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) =
            changed(key, TrackDetails::kept)

        override fun onMetadataChanged(metadata: MediaMetadata?) =
            changed(key) { TrackDetails.from(it.controller.metadata()) }
    }
}
