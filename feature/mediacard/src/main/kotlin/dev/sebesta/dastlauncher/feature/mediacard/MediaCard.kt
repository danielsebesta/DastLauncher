package dev.sebesta.dastlauncher.feature.mediacard

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import kotlin.math.abs

/**
 * Home media controls above favourites (spec 2.6). Stateless: the caller binds session data and handles
 * [MediaCardEvent]s; this composable never talks to [android.media.session.MediaSessionManager].
 *
 * The card has no container of its own: text and controls sit straight on the wallpaper in the on-wallpaper
 * roles and the cover is a thumbnail at the right edge. A tap on the card or the cover toggles play/pause, a
 * long press opens the player, and a horizontal swipe skips tracks (left for next, right for previous).
 * Hiding the card stays in the overflow menu, so the swipe no longer dismisses it. Every gesture keeps its
 * button: transport controls stay 48 dp targets and TalkBack gets the same actions on the title.
 *
 * A track change is one spring transition: cover, title and artist slide a little in the skip's direction
 * (next rightwards, previous leftwards), crossfade and scale on the expressive motion scheme, the progress
 * squiggle springs back instead of jumping, and a track without artwork morphs to the glyph in the same
 * slot. The transition retargets mid-flight, so fast skipping settles on the last track without queueing,
 * and under reduced motion the swap is instant. TalkBack hears the new track once it has stayed put.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MediaCardBody(
    state: MediaCardState,
    onEvent: (MediaCardEvent) -> Unit,
) {
    val colors = DastTheme.onWallpaperColors
    val openLabel = stringResource(R.string.media_card_open_session, state.sessionAppLabel)
    val playPauseLabel = stringResource(
        if (state.transport.isPlaying) R.string.media_card_pause else R.string.media_card_play,
    )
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
    var swipeOffset by remember { mutableFloatStateOf(0f) }
    val thresholdPx = with(LocalDensity.current) { Sizes.MediaSwipeThreshold.toPx() }
    val haptics = LocalHapticFeedback.current
    var thresholdBuzzed by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.Small),
    ) {
        // Gesture layer behind the controls: tap toggles play/pause, long press opens the player, and a
        // horizontal drag past the threshold skips. It only claims a drag after the touch slop, and the
        // seek line and buttons above it consume their own touches first, so the gestures do not compete.
        Box(
            modifier = Modifier
                .matchParentSize()
                .clearAndSetSemantics { }
                .combinedClickable(
                    onClick = { dispatch(MediaCardEvent.PlayPause) },
                    onLongClick = { dispatch(MediaCardEvent.OpenSession) },
                )
                .pointerInput(thresholdPx) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            swipeOffset = 0f
                            thresholdBuzzed = 0f
                        },
                        onDragEnd = {
                            when (mediaSwipeAction(swipeOffset, thresholdPx)) {
                                MediaSwipeAction.Next -> dispatch(MediaCardEvent.Next)
                                MediaSwipeAction.Previous -> dispatch(MediaCardEvent.Previous)
                                MediaSwipeAction.None -> Unit
                            }
                            swipeOffset = 0f
                        },
                        onDragCancel = { swipeOffset = 0f },
                    ) { change, dragAmount ->
                        change.consume()
                        swipeOffset += dragAmount
                        val crossed = mediaSwipeProgress(swipeOffset, thresholdPx)
                        if (abs(crossed) >= 1f && thresholdBuzzed == 0f) {
                            thresholdBuzzed = crossed
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    }
                },
        )
        CompositionLocalProvider(LocalContentColor provides colors.onWallpaper) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { translationX = swipeOffset * SWIPE_FOLLOW_SHARE }
                    .padding(horizontal = Spacing.Large, vertical = Spacing.Small)
                    .semantics {
                        onClick(label = playPauseLabel) {
                            dispatch(MediaCardEvent.PlayPause)
                            true
                        }
                        onLongClick(label = openLabel) {
                            dispatch(MediaCardEvent.OpenSession)
                            true
                        }
                        customActions = listOf(
                            CustomAccessibilityAction(openLabel) {
                                dispatch(MediaCardEvent.OpenSession)
                                true
                            },
                        )
                    },
                horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.Small),
                ) {
                    PlayerHeader(state = state, onEvent = dispatch)
                    TrackIdentity(
                        snapshot = snapshot,
                        direction = direction,
                        announcedLabel = announcedLabel,
                        openLabel = openLabel,
                        playPauseLabel = playPauseLabel,
                        onPlayPause = { dispatch(MediaCardEvent.PlayPause) },
                        onOpen = { dispatch(MediaCardEvent.OpenSession) },
                    )
                    // Previous, the progress and next keep a physical left-to-right order in every language.
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        TransportRow(state = state, onEvent = dispatch)
                    }
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Spacing.Small),
                ) {
                    if (state.showAlbumArt) {
                        CoverThumbnail(
                            snapshot = snapshot,
                            direction = direction,
                            openLabel = openLabel,
                            playPauseLabel = playPauseLabel,
                            onPlayPause = { dispatch(MediaCardEvent.PlayPause) },
                            onOpen = { dispatch(MediaCardEvent.OpenSession) },
                        )
                    }
                    PlayPauseButton(transport = state.transport, onEvent = dispatch)
                }
            }
        }
        SkipHint(offsetPx = swipeOffset, thresholdPx = thresholdPx)
    }
}

/** The skip icon that fades in on the side the swipe is heading to, once the drag is under way. */
@Composable
private fun SkipHint(offsetPx: Float, thresholdPx: Float) {
    val progress = mediaSwipeProgress(offsetPx, thresholdPx)
    if (progress == 0f) return
    val next = progress < 0f
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.Large),
        contentAlignment = if (next) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Icon(
            painter = painterResource(
                if (next) R.drawable.mediacard_ic_skip_next else R.drawable.mediacard_ic_skip_previous,
            ),
            contentDescription = null,
            tint = DastTheme.onWallpaperColors.onWallpaper.copy(alpha = abs(progress)),
            modifier = Modifier.size(Sizes.MinTouchTarget),
        )
    }
}

/** The player's app name, the player switcher when two or more play, and the card's own menu. */
@Composable
private fun PlayerHeader(state: MediaCardState, onEvent: (MediaCardEvent) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = state.sessionAppLabel,
            style = DastTheme.onWallpaperColors.shadowed(MaterialTheme.typography.labelLarge),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        state.sessionSwitcherLabel?.let { label ->
            SessionSwitcherChip(label = label, onClick = { onEvent(MediaCardEvent.StepSession) })
        }
        MediaOverflowMenu(onHide = { onEvent(MediaCardEvent.Hide) })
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

// The card follows the finger at a reduced share, so the skip reads as a nudge rather than a dismissal.
private const val SWIPE_FOLLOW_SHARE = 0.35f
