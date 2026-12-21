package dev.sebesta.dastlauncher.data.media

import java.time.Duration
import java.time.Instant

internal class MediaCardBuilder(
    private val sessionOf: (String) -> SessionState?,
    private val snapshots: () -> List<MediaSessionSnapshot>,
    private val appLabelOf: (String) -> String,
    private val clock: () -> Instant,
    private val pausedDuration: () -> Duration? = { MediaCardSelector.pausedVisibleDuration },
) {
    var visibleKey: String? = null
        private set

    fun build(availability: MediaProfileAvailability): MediaCardContent? {
        val selection =
            MediaCardSelector.select(
                sessions = snapshots(),
                now = clock(),
                keepPausedPlayerBriefly = true,
                profileAvailability = availability,
                pausedDuration = pausedDuration(),
            )
        return cardContent(selection)
    }

    fun reset() {
        visibleKey = null
    }

    private fun cardContent(selection: MediaCardSelection): MediaCardContent? {
        val visible = selection.visibleSession
        val transport = selection.transport
        val state = visible?.let { sessionOf(it.key) }
        if (visible == null || transport == null || state == null) {
            visibleKey = null
            return null
        }
        visibleKey = visible.key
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
            transport = transport,
        )
    }
}
