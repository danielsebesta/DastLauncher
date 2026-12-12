package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.mediacard.preview.MediaCardPreviewData
import dev.sebesta.dastlauncher.feature.mediacard.preview.MediaCardPreviewTheme
import dev.sebesta.dastlauncher.feature.mediacard.preview.PreviewMediaCardConditions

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
                    onEvent(MediaCardEvent.Hide)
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
    val onWallpaperColors = DastTheme.onWallpaperColors
    // One contained unit (components.md): the resolver's scrim is the container colour, so on a low-contrast
    // wallpaper it wraps the whole player; when it is transparent the on-wallpaper roles already reach 4.5:1.
    Card(
        shape = MaterialTheme.shapes.medium,
        colors =
        CardDefaults.cardColors(
            containerColor = onWallpaperColors.scrim,
            contentColor = onWallpaperColors.onWallpaper,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Small),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.Medium),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
                verticalAlignment = Alignment.Top,
            ) {
                TrackIdentity(
                    state = state,
                    openLabel = openLabel,
                    onOpen = { onEvent(MediaCardEvent.OpenSession) },
                    onStepSession = { onEvent(MediaCardEvent.StepSession) },
                    modifier = Modifier.weight(1f),
                )
                MediaOverflowMenu(onHide = { onEvent(MediaCardEvent.Hide) })
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                TransportButtonGroup(transport = state.transport, onEvent = onEvent)
            }
        }
    }
}

@PreviewMediaCardConditions
@Composable
private fun MediaCardPreview() {
    MediaCardPreviewTheme {
        MediaCard(state = MediaCardPreviewData.playing, onEvent = {})
    }
}
