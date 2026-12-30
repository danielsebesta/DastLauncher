package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

@Composable
internal fun BoxScope.MediaCardLayout(
    state: MediaCardState,
    snapshot: TrackSnapshot,
    direction: TrackChangeDirection,
    announcedLabel: String,
    onEvent: (MediaCardEvent) -> Unit,
) {
    val openLabel = stringResource(R.string.media_card_open_session, state.sessionAppLabel)
    val actions = cardActions(state.transport, openLabel, onEvent)
    val cover = rememberHeldCover(snapshot).shown
    if (state.showAlbumArt) MediaCoverGlow(art = cover.art, modifier = Modifier.matchParentSize())
    val open = { onEvent(MediaCardEvent.OpenSession) }
    Box(Modifier.matchParentSize().clearAndSetSemantics { }.clickable(onClick = open))
    val wave = remember { MediaLightWave() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = Spacing.Medium,
                top = Spacing.Medium,
                end = Spacing.ExtraSmall,
                bottom = if (state.progress?.seekable == true) Sizes.MediaSeekTouch else Spacing.Medium,
            ),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (state.showAlbumArt) {
            CoverThumbnail(cover = cover, direction = direction)
        }
        TrackIdentity(
            snapshot = snapshot,
            direction = direction,
            announcedLabel = announcedLabel,
            openLabel = openLabel,
            onOpen = open,
            modifier = Modifier
                .weight(1f)
                .semantics { customActions = actions },
        )
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            TransportRow(transport = state.transport, onEvent = onEvent, wave = wave)
        }
    }
    MediaLightWaveOverlay(wave = wave, modifier = Modifier.matchParentSize())
    state.progress?.let { progress ->
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            MediaProgressHairline(
                progress = progress,
                playing = state.transport.isPlaying,
                onSeek = { onEvent(MediaCardEvent.SeekTo(it)) },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun cardActions(
    transport: MediaCardTransport,
    openLabel: String,
    onEvent: (MediaCardEvent) -> Unit,
): List<CustomAccessibilityAction> {
    val previousLabel = stringResource(R.string.media_card_previous)
    val dismissLabel = stringResource(R.string.media_card_dismiss)
    return buildList {
        add(
            CustomAccessibilityAction(openLabel) {
                onEvent(MediaCardEvent.OpenSession)
                true
            },
        )
        if (transport.showPrevious && transport.previousEnabled) {
            add(
                CustomAccessibilityAction(previousLabel) {
                    onEvent(MediaCardEvent.Previous)
                    true
                },
            )
        }
        add(
            CustomAccessibilityAction(dismissLabel) {
                onEvent(MediaCardEvent.Dismiss)
                true
            },
        )
    }
}
