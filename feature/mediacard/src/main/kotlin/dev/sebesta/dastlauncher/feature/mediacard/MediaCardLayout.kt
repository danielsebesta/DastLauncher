package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/** The track and its cover, the progress line under them and the transport buttons at the bottom. */
@Composable
internal fun MediaCardLayout(
    state: MediaCardState,
    snapshot: TrackSnapshot,
    direction: TrackChangeDirection,
    announcedLabel: String,
    onEvent: (MediaCardEvent) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(Spacing.Large),
        verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
    ) {
        MediaCardHeader(state, snapshot, direction, announcedLabel, onEvent)
        // The progress line and the transport keep a physical left-to-right order in every language.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            state.progress?.let { progress ->
                MediaProgressLine(
                    progress = progress,
                    playing = state.transport.isPlaying,
                    onSeek = { onEvent(MediaCardEvent.SeekTo(it)) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TransportRow(transport = state.transport, onEvent = onEvent)
                state.sessionSwitcherLabel?.let { label ->
                    SessionSwitcherChip(label = label, onClick = { onEvent(MediaCardEvent.StepSession) })
                }
            }
        }
    }
}

/** The player's name, title and artist, with the cover at the trailing edge. */
@Composable
private fun MediaCardHeader(
    state: MediaCardState,
    snapshot: TrackSnapshot,
    direction: TrackChangeDirection,
    announcedLabel: String,
    onEvent: (MediaCardEvent) -> Unit,
) {
    val openLabel = stringResource(R.string.media_card_open_session, state.sessionAppLabel)
    val playPauseLabel = stringResource(
        if (state.transport.isPlaying) R.string.media_card_pause else R.string.media_card_play,
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Large),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = state.sessionAppLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            TrackIdentity(
                snapshot = snapshot,
                direction = direction,
                announcedLabel = announcedLabel,
                openLabel = openLabel,
                playPauseLabel = playPauseLabel,
                onPlayPause = { onEvent(MediaCardEvent.PlayPause) },
                onOpen = { onEvent(MediaCardEvent.OpenSession) },
                modifier = Modifier.semantics {
                    customActions = listOf(
                        CustomAccessibilityAction(openLabel) {
                            onEvent(MediaCardEvent.OpenSession)
                            true
                        },
                    )
                },
            )
        }
        if (state.showAlbumArt) {
            CoverThumbnail(
                snapshot = snapshot,
                direction = direction,
                onPlayPause = { onEvent(MediaCardEvent.PlayPause) },
                onOpen = { onEvent(MediaCardEvent.OpenSession) },
            )
        }
    }
}
