package dev.sebesta.dastlauncher.feature.mediacard

/**
 * Which way a track change travels on the card. [Next] slides rightwards and [Previous] leftwards, so the
 * incoming cover and text enter from the side opposite the travel and the outgoing ones leave towards it.
 * The direction is physical, not layout-relative: previous and next keep their sides in every language,
 * like the transport row.
 */
internal enum class TrackChangeDirection(val travelSign: Float) {
    Next(travelSign = 1f),
    Previous(travelSign = -1f),
}

/** The direction a finished swipe asks the next track change to travel in; a short swipe asks for nothing. */
internal fun trackChangeDirection(action: MediaSwipeAction): TrackChangeDirection? = when (action) {
    MediaSwipeAction.Next -> TrackChangeDirection.Next
    MediaSwipeAction.Previous -> TrackChangeDirection.Previous
    MediaSwipeAction.None -> null
}

/**
 * Where the incoming track starts, as a share of its own width: against the travel, so a next track starts
 * left of its place and settles moving right. The share is small enough that the text never leaves the card
 * or pushes the favourites under it, and the spring does the rest.
 */
internal fun trackEnterOffsetFraction(direction: TrackChangeDirection): Float =
    -direction.travelSign * TRACK_SHIFT_FRACTION

/** Where the outgoing track ends, the same share towards the travel. */
internal fun trackExitOffsetFraction(direction: TrackChangeDirection): Float =
    direction.travelSign * TRACK_SHIFT_FRACTION

/** The incoming cover starts a little small and grows into its place; the text barely scales. */
internal const val COVER_ENTER_SCALE = 0.86f
internal const val COVER_EXIT_SCALE = 0.92f
internal const val TEXT_ENTER_SCALE = 0.97f
internal const val TEXT_EXIT_SCALE = 0.99f

private const val TRACK_SHIFT_FRACTION = 0.18f

/**
 * What makes two states the same track for the transition. The player is part of it, so stepping to another
 * session animates even when both play a song with the same name. Artwork is not: a late or refreshed bitmap
 * for the same track must not replay the whole transition, only its own presence change does.
 */
internal fun trackIdentityKey(sessionAppLabel: String, title: String, artist: String): String =
    listOf(sessionAppLabel, title, artist).joinToString(separator = "\u0000")

/**
 * The one line TalkBack hears for a track: title and artist, either alone when the other is blank, and the
 * player's name when the session reports neither, so the announcement is never empty.
 */
internal fun trackAnnouncementLabel(title: String, artist: String, sessionAppLabel: String): String =
    listOf(title, artist).filter { it.isNotBlank() }.joinToString(separator = ", ")
        .ifBlank { sessionAppLabel }

/**
 * Remembers which way the next track change should travel. A skip pressed or swiped on the card notes its
 * direction here before the event leaves; the change that follows consumes it. A change nobody on the card
 * asked for, a track ending or a skip in the player itself, travels as [TrackChangeDirection.Next], the
 * way playback normally moves.
 *
 * Rapid skipping only ever overwrites the note, so the transition always runs to the last track asked for
 * and never queues the ones in between. A note older than [PENDING_DIRECTION_TTL_MS] is stale, the skip
 * plainly did not change the track, and is dropped instead of steering a later unrelated change.
 */
internal class TrackDirectionTracker(initialTrackKey: String) {
    private var lastTrackKey: String = initialTrackKey
    private var current: TrackChangeDirection = TrackChangeDirection.Next
    private var pending: TrackChangeDirection? = null
    private var pendingAtMs: Long = 0L

    /** A next or previous asked for on the card, by button or swipe, at [nowMs] on a monotonic clock. */
    fun noteSkip(direction: TrackChangeDirection, nowMs: Long) {
        pending = direction
        pendingAtMs = nowMs
    }

    /**
     * The direction for the track now showing. Called on every composition with the current [trackKey];
     * only a key that differs from the last one is a change and consumes the pending note, so recompositions
     * of the same track keep the direction the running transition started with.
     */
    fun directionFor(trackKey: String, nowMs: Long): TrackChangeDirection {
        if (trackKey == lastTrackKey) return current
        lastTrackKey = trackKey
        val noted = pending?.takeIf { nowMs - pendingAtMs <= PENDING_DIRECTION_TTL_MS }
        pending = null
        current = noted ?: TrackChangeDirection.Next
        return current
    }
}

private const val PENDING_DIRECTION_TTL_MS = 4_000L

/**
 * How long a new track must stay before TalkBack hears it. Skipping through a queue restarts the wait on
 * every change, so only the track the user lands on is announced, once, instead of every one passed.
 */
internal const val TRACK_ANNOUNCE_SETTLE_MS = 700L
