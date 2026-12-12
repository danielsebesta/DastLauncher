package dev.sebesta.dastlauncher.data.media

import dev.sebesta.dastlauncher.core.media.MediaCardSelection
import dev.sebesta.dastlauncher.core.media.MediaCardSelector
import dev.sebesta.dastlauncher.core.media.MediaPlaybackState
import dev.sebesta.dastlauncher.core.media.MediaProfileAvailability
import dev.sebesta.dastlauncher.core.media.MediaSessionSnapshot
import java.time.Instant

/**
 * Runs [MediaCardSelector] over the tracked sessions and turns the choice into [MediaCardContent]. It also owns the
 * player-switcher pin: [step] moves the card to the next qualifying session until the automatic choice retakes it.
 */
internal class MediaCardBuilder(
    private val sessionOf: (String) -> SessionState?,
    private val snapshots: () -> List<MediaSessionSnapshot>,
    private val appLabelOf: (String) -> String,
    private val clock: () -> Instant,
) {
    private var lastSelection = emptySelection()
    private var pinnedKey: String? = null

    /** Key of the session the last [build] chose; transport commands act on it. */
    var visibleKey: String? = null
        private set

    /** Steps the card to the next qualifying, unhidden session when at least two qualify. */
    fun step() {
        val keys =
            lastSelection
                .qualifyingKeys
                .filter { key -> sessionOf(key)?.let { !it.isHidden() } == true }
        if (keys.size < 2) return
        val next = keys[(keys.indexOf(visibleKey) + 1) % keys.size]
        pinnedKey = next.takeIf { it != visibleKey }
    }

    /** Recomputes the selection and returns the card content, or null when no session qualifies. */
    fun build(availability: MediaProfileAvailability): MediaCardContent? {
        val now = clock()
        val all = snapshots()
        val selection =
            MediaCardSelector.select(
                sessions = all,
                now = now,
                keepPausedPlayerBriefly = true,
                profileAvailability = availability,
            )
        lastSelection = selection
        return cardContent(selection, all, now, availability)
    }

    /** Called when sessions are cleared so a later build starts from a clean selection. */
    fun reset() {
        pinnedKey = null
        visibleKey = null
        lastSelection = emptySelection()
    }

    private fun cardContent(
        selection: MediaCardSelection,
        snapshots: List<MediaSessionSnapshot>,
        now: Instant,
        availability: MediaProfileAvailability,
    ): MediaCardContent? {
        // A stepped-to session wins over the selector's pick while it still qualifies and is not hidden.
        val pinnedSelection = pinnedSelection(snapshots, selection.qualifyingKeys, now, availability)
        val effective = pinnedSelection?.takeIf { it.visibleSession != null } ?: selection
        val visible = effective.visibleSession
        val transport = effective.transport
        val state = visible?.let { sessionOf(it.key) }
        if (visible == null || transport == null || state == null) {
            visibleKey = null
            return null
        }
        visibleKey = visible.key
        val qualifying = selection.qualifyingKeys
        val index = qualifying.indexOf(visible.key).takeIf { it >= 0 && qualifying.size >= 2 }
        val label = appLabelOf(visible.packageName)
        return MediaCardContent(
            packageName = visible.packageName,
            appLabel = label,
            title = state.title.ifBlank { label },
            artist = state.artist,
            track = visible.track,
            artwork = state.artwork,
            positionMs = state.positionMs,
            durationMs = state.durationMs,
            seekable = state.seekable,
            transport = transport,
            switcherIndex = index,
            switcherCount = qualifying.size,
        )
    }

    private fun pinnedSelection(
        snapshots: List<MediaSessionSnapshot>,
        qualifying: List<String>,
        now: Instant,
        availability: MediaProfileAvailability,
    ): MediaCardSelection? {
        val key = pinnedKey ?: return null
        val snapshot = snapshots.firstOrNull { it.key == key }
        val state = sessionOf(key)
        if (snapshot == null || state == null) {
            pinnedKey = null
            return null
        }
        if (key !in qualifying || state.isHidden()) {
            pinnedKey = null
            return null
        }
        return MediaCardSelector.select(
            sessions = listOf(snapshot),
            now = now,
            keepPausedPlayerBriefly = true,
            profileAvailability = availability,
        )
    }

    /** Mirrors `MediaCardSelector`'s hide rule so the switcher never lands on a hidden session. */
    private fun SessionState.isHidden(): Boolean {
        if (!locallyHidden) return false
        val playing =
            playbackState == MediaPlaybackState.Playing ||
                playbackState == MediaPlaybackState.Buffering
        val resumedOnNewTrack = hiddenTrack != null && playing && track != hiddenTrack
        return !resumedOnNewTrack
    }

    private fun emptySelection() =
        MediaCardSelector.select(emptyList(), clock(), keepPausedPlayerBriefly = true)
}
