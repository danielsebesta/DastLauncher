package dev.sebesta.dastlauncher.feature.mediacard

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/**
 * Home media controls above favourites (spec 2.6). Stateless: the caller binds session data and handles
 * [MediaCardEvent]s; this composable never talks to [android.media.session.MediaSessionManager].
 *
 * The card is one tonal surface, so nothing sits straight on the wallpaper: the player's name, title and artist
 * with the cover at the trailing edge, the progress line, then previous, play or pause and next. See
 * [MediaCardSurface] for the gestures; every gesture keeps a button or a TalkBack action.
 *
 * A track change is one spring transition: cover, title and artist slide a little in the skip's direction
 * (next rightwards, previous leftwards), crossfade and scale on the expressive motion scheme, the progress
 * squiggle springs back instead of jumping, and a track without artwork morphs to the glyph in the same
 * slot. The transition retargets mid-flight, so fast skipping settles on the last track without queueing,
 * and under reduced motion the swap is instant. TalkBack hears the new track once it has stayed put.
 */
@Composable
fun MediaCard(
    state: MediaCardState,
    onEvent: (MediaCardEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    ExpressiveMotion {
        val motion = state.motion
        val showCard = motion != MediaCardMotion.Collapsing
        val enter =
            fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()) +
                slideInVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()) { it / 2 }
        val exit =
            fadeOut(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()) +
                slideOutVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()) { it / 2 }
        AnimatedVisibility(
            visible = showCard,
            enter = enter,
            exit = exit,
            modifier = modifier,
        ) {
            MediaCardBody(state = state, onEvent = onEvent)
        }
    }
}

@Composable
private fun MediaCardBody(
    state: MediaCardState,
    onEvent: (MediaCardEvent) -> Unit,
) {
    val snapshot = TrackSnapshot(
        key = trackIdentityKey(state.sessionAppLabel, state.title, state.artist),
        title = state.title,
        artist = state.artist,
        art = state.albumArt?.takeIf { state.showAlbumArt },
    )
    // The direction is noted when a skip is asked for on the card and consumed by the change that follows;
    // a change from the player itself travels as next. See TrackDirectionTracker.
    val directionTracker = remember { TrackDirectionTracker(snapshot.key) }
    val direction = directionTracker.directionFor(snapshot.key, SystemClock.uptimeMillis())
    val dispatch: (MediaCardEvent) -> Unit = { event ->
        event.skipDirection()?.let { directionTracker.noteSkip(it, SystemClock.uptimeMillis()) }
        onEvent(event)
    }

    val announcedLabel = rememberAnnouncedTrackLabel(
        trackKey = snapshot.key,
        label = trackAnnouncementLabel(state.title, state.artist, state.sessionAppLabel),
    )
    MediaCardSurface(onEvent = dispatch, modifier = Modifier.padding(vertical = Spacing.Small)) {
        MediaCardLayout(state, snapshot, direction, announcedLabel, dispatch)
    }
}

/** The direction an event asked for on the card asks the next track change to travel in, if any. */
private fun MediaCardEvent.skipDirection(): TrackChangeDirection? = when (this) {
    MediaCardEvent.Next, MediaCardEvent.StepSession -> TrackChangeDirection.Next
    MediaCardEvent.Previous -> TrackChangeDirection.Previous
    else -> null
}

/**
 * The label TalkBack currently hears for the track. It only moves to a new track once that track has
 * stayed put: rapid skipping restarts the wait, so the queue passed on the way is never read out, and
 * the first track shown is not announced at all. The wait runs on frame time, the same clock as the
 * transition it follows.
 */
@Composable
private fun rememberAnnouncedTrackLabel(trackKey: String, label: String): String {
    var announcedLabel by remember { mutableStateOf(label) }
    var armed by remember { mutableStateOf(false) }
    LaunchedEffect(trackKey) {
        if (!armed) {
            armed = true
            return@LaunchedEffect
        }
        val startMs = withFrameMillis { it }
        var elapsedMs = 0L
        while (elapsedMs < TRACK_ANNOUNCE_SETTLE_MS) {
            elapsedMs = withFrameMillis { it } - startMs
        }
        announcedLabel = label
    }
    return announcedLabel
}
