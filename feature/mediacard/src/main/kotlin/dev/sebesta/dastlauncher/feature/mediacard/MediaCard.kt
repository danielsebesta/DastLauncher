package dev.sebesta.dastlauncher.feature.mediacard

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

@Composable
fun MediaCard(
    state: MediaCardState,
    onEvent: (MediaCardEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    ExpressiveMotion {
        val visibility = rememberCardVisibility(state.motion)
        val enter =
            fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()) +
                expandVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
        val exit =
            fadeOut(animationSpec = MaterialTheme.motionScheme.fastEffectsSpec()) +
                shrinkVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
        AnimatedVisibility(
            visibleState = visibility,
            enter = enter,
            exit = exit,
            modifier = modifier,
        ) {
            MediaCardBody(state = state, onEvent = onEvent)
        }
    }
}

@Composable
private fun rememberCardVisibility(motion: MediaCardMotion): MutableTransitionState<Boolean> {
    var opened by rememberSaveable { mutableStateOf(motion != MediaCardMotion.Appearing) }
    val visibility = remember { MutableTransitionState(opened) }
    visibility.targetState = motion != MediaCardMotion.Collapsing
    SideEffect { opened = true }
    return visibility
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
        art = state.albumArt,
    )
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
    MediaCardSurface(
        resetKey = snapshot.key,
        shown = state.motion != MediaCardMotion.Collapsing,
        onDismiss = { onEvent(MediaCardEvent.Dismiss) },
        modifier = Modifier.padding(vertical = Spacing.Small),
    ) {
        MediaCardLayout(state, snapshot, direction, announcedLabel, dispatch)
    }
}

private fun MediaCardEvent.skipDirection(): TrackChangeDirection? = when (this) {
    MediaCardEvent.Next -> TrackChangeDirection.Next
    MediaCardEvent.Previous -> TrackChangeDirection.Previous
    else -> null
}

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
