package dev.sebesta.dastlauncher.data.media

import dev.sebesta.dastlauncher.core.model.ProfileKind
import java.time.Duration
import java.time.Instant

internal object MediaCardSelector {
    val pausedVisibleDuration: Duration = Duration.ofMinutes(15)

    fun select(
        sessions: List<MediaSessionSnapshot>,
        now: Instant,
        keepPausedPlayerBriefly: Boolean,
        profileAvailability: MediaProfileAvailability = MediaProfileAvailability(),
        pausedDuration: Duration? = pausedVisibleDuration,
    ): MediaCardSelection {
        val qualifying =
            sessions
                .filter { it.isProfileAvailable(profileAvailability) }
                .filter { it.isQualifying(now, keepPausedPlayerBriefly, pausedDuration) }
                .sortedBy { it.listOrder }

        val active = qualifying.sortedWith(sessionPriority).firstOrNull { session -> !session.hidesCard() }
        val switcherIndex =
            if (active != null && qualifying.size >= 2) {
                qualifying.indexOf(active).takeIf { index -> index >= 0 }
            } else {
                null
            }
        return if (active == null) {
            MediaCardSelection(
                visibleSession = null,
                transport = null,
                switcherIndex = null,
                qualifyingKeys = qualifying.map { it.key },
            )
        } else {
            MediaCardSelection(
                visibleSession = active,
                transport = transportButtons(active),
                switcherIndex = switcherIndex,
                qualifyingKeys = qualifying.map { it.key },
            )
        }
    }

    private fun MediaSessionSnapshot.hidesCard(): Boolean {
        val remembered = hiddenTrack
        val playing =
            playbackState == MediaPlaybackState.Playing || playbackState == MediaPlaybackState.Buffering
        val resumedOnNewTrack = locallyHidden && remembered != null && playing && track != remembered
        return locallyHidden && !resumedOnNewTrack
    }

    private val sessionPriority =
        compareBy<MediaSessionSnapshot> { it.playbackState.preferenceRank() }
            .thenBy { it.listOrder }

    private fun MediaSessionSnapshot.isProfileAvailable(availability: MediaProfileAvailability): Boolean =
        when (profileKind) {
            ProfileKind.Personal -> true

            ProfileKind.Work,
            ProfileKind.Clone,
            -> availability.workProfileAvailable

            ProfileKind.Private -> availability.privateSpaceAvailable
        }

    private fun MediaSessionSnapshot.isQualifying(
        now: Instant,
        keepPausedPlayerBriefly: Boolean,
        pausedDuration: Duration?,
    ): Boolean =
        when (playbackState) {
            MediaPlaybackState.Playing,
            MediaPlaybackState.Buffering,
            -> true

            MediaPlaybackState.Paused -> isPausedWithinKeepWindow(now, keepPausedPlayerBriefly, pausedDuration)

            MediaPlaybackState.None,
            MediaPlaybackState.Stopped,
            MediaPlaybackState.Error,
            -> false
        }

    /**
     * A paused card stays for [pausedDuration] after the pause (Daniel: pausing must not make the player
     * vanish at once), then collapses. A null duration keeps it until the session goes or the user hides it;
     * [Duration.ZERO] collapses it immediately, which is the setting's off position.
     */
    private fun MediaSessionSnapshot.isPausedWithinKeepWindow(
        now: Instant,
        keepPausedPlayerBriefly: Boolean,
        pausedDuration: Duration?,
    ): Boolean {
        if (!keepPausedPlayerBriefly) {
            return false
        }
        val pausedInstant = pausedAt ?: return false
        if (pausedDuration == null) {
            return true
        }
        return now.isBefore(pausedInstant.plus(pausedDuration))
    }

    private fun MediaPlaybackState.preferenceRank(): Int =
        when (this) {
            MediaPlaybackState.Playing,
            MediaPlaybackState.Buffering,
            -> 0

            MediaPlaybackState.Paused -> 1

            MediaPlaybackState.None,
            MediaPlaybackState.Stopped,
            MediaPlaybackState.Error,
            -> 2
        }

    private fun transportButtons(session: MediaSessionSnapshot): MediaTransportButtons {
        val actions = session.transportActions
        val playing =
            session.playbackState == MediaPlaybackState.Playing ||
                session.playbackState == MediaPlaybackState.Buffering
        val stopIncluded = actions.shouldOfferStop()
        val playPauseEnabled =
            if (playing) {
                actions.canPause()
            } else {
                actions.canPlay()
            }
        return MediaTransportButtons(
            previousEnabled = actions.canSkipToPrevious(),
            playPauseEnabled = playPauseEnabled,
            isPlaying = playing,
            nextEnabled = actions.canSkipToNext(),
            stopIncluded = stopIncluded,
            stopEnabled = stopIncluded && actions.canStop(),
        )
    }
}
