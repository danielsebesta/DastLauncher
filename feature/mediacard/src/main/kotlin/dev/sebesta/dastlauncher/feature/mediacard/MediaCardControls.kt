package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes

/** Previous, play or pause and next, with stop at the end for players that offer it. */
@Composable
internal fun TransportRow(
    transport: MediaCardTransport,
    onEvent: (MediaCardEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (transport.showPrevious) {
            TransportIconButton(
                icon = R.drawable.mediacard_ic_skip_previous,
                label = stringResource(R.string.media_card_previous),
                enabled = transport.previousEnabled,
                onClick = { onEvent(MediaCardEvent.Previous) },
            )
        }
        PlayPauseButton(transport = transport, onEvent = onEvent)
        if (transport.showNext) {
            TransportIconButton(
                icon = R.drawable.mediacard_ic_skip_next,
                label = stringResource(R.string.media_card_next),
                enabled = transport.nextEnabled,
                onClick = { onEvent(MediaCardEvent.Next) },
            )
        }
        if (transport.showStop) {
            TransportIconButton(
                icon = R.drawable.mediacard_ic_stop,
                label = stringResource(R.string.media_card_stop),
                enabled = transport.stopEnabled,
                onClick = { onEvent(MediaCardEvent.Stop) },
            )
        }
    }
}

@Composable
private fun PlayPauseButton(
    transport: MediaCardTransport,
    onEvent: (MediaCardEvent) -> Unit,
) {
    FilledIconButton(
        onClick = { onEvent(MediaCardEvent.PlayPause) },
        enabled = transport.playPauseEnabled,
        modifier = Modifier.size(width = Sizes.MediaPlayButtonWidth, height = Sizes.MinTouchTarget),
    ) {
        Icon(
            painter = painterResource(
                if (transport.isPlaying) R.drawable.mediacard_ic_pause else R.drawable.mediacard_ic_play,
            ),
            contentDescription = stringResource(
                if (transport.isPlaying) R.string.media_card_pause else R.string.media_card_play,
            ),
        )
    }
}

@Composable
private fun TransportIconButton(
    icon: Int,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(Sizes.MinTouchTarget)) {
        Icon(painter = painterResource(icon), contentDescription = label)
    }
}
