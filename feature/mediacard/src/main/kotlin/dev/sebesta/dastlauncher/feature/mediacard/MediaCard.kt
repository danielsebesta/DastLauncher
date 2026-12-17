package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/**
 * Home media controls above favourites (spec 2.6). Stateless: the caller binds session data and handles
 * [MediaCardEvent]s; this composable never talks to [android.media.session.MediaSessionManager].
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MediaCard(
    state: MediaCardState,
    onEvent: (MediaCardEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    ExpressiveMotion {
        val motion = state.motion
        val showCard = motion != MediaCardMotion.Collapsing
        val dismissState = rememberSwipeToDismissBoxState(
            confirmValueChange = { value ->
                if (value != SwipeToDismissBoxValue.Settled) {
                    onEvent(MediaCardEvent.Dismiss)
                }
                true
            },
        )
        LaunchedEffect(motion) {
            if (motion == MediaCardMotion.Appearing) {
                dismissState.reset()
            }
        }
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
            SwipeToDismissBox(
                state = dismissState,
                enableDismissFromStartToEnd = true,
                enableDismissFromEndToStart = true,
                backgroundContent = {},
            ) {
                MediaCardBody(state = state, onEvent = onEvent)
            }
        }
    }
}

@Composable
private fun MediaCardBody(
    state: MediaCardState,
    onEvent: (MediaCardEvent) -> Unit,
) {
    val openLabel = stringResource(R.string.media_card_open_session, state.sessionAppLabel)
    val container = MaterialTheme.colorScheme.secondaryContainer
    val art = state.albumArt?.takeIf { state.showAlbumArt }
    // One contained unit, like the system's own player: the artwork fills the card under a wash of the container
    // colour, so the controls read the same over any cover and any wallpaper.
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.Small)
            .clip(MaterialTheme.shapes.extraLarge)
            .background(container),
    ) {
        // A tap anywhere off the controls, on the cover or around the title, opens the player as the system's card
        // does. TalkBack reaches the same action through the title, so this layer stays out of its way.
        Box(
            modifier = Modifier
                .matchParentSize()
                .clearAndSetSemantics { }
                .clickable(onClick = { onEvent(MediaCardEvent.OpenSession) }),
        )
        if (art != null) ArtworkBackdrop(art = art, wash = container, modifier = Modifier.matchParentSize())
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSecondaryContainer) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.Large),
                verticalArrangement = Arrangement.spacedBy(Spacing.Small),
            ) {
                PlayerHeader(state = state, onEvent = onEvent)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TrackIdentity(
                        state = state,
                        openLabel = openLabel,
                        onOpen = { onEvent(MediaCardEvent.OpenSession) },
                        modifier = Modifier.weight(1f),
                    )
                    PlayPauseButton(transport = state.transport, onEvent = onEvent)
                }
                // Previous, the progress and next keep a physical left-to-right order in every language.
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    TransportRow(state = state, onEvent = onEvent)
                }
            }
        }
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
            style = MaterialTheme.typography.labelLarge,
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
