package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes

@Composable
internal fun TransportRow(
    transport: MediaCardTransport,
    onEvent: (MediaCardEvent) -> Unit,
    modifier: Modifier = Modifier,
    wave: MediaLightWave? = null,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlayPauseButton(transport = transport, onEvent = onEvent, wave = wave)
        if (transport.showNext) {
            TransportIconButton(
                icon = R.drawable.mediacard_ic_skip_next,
                label = stringResource(R.string.media_card_next),
                enabled = transport.nextEnabled,
                wave = wave,
                onClick = { onEvent(MediaCardEvent.Next) },
            )
        }
        if (transport.showStop) {
            TransportIconButton(
                icon = R.drawable.mediacard_ic_stop,
                label = stringResource(R.string.media_card_stop),
                enabled = transport.stopEnabled,
                wave = wave,
                onClick = { onEvent(MediaCardEvent.Stop) },
            )
        }
    }
}

@Composable
private fun PlayPauseButton(
    transport: MediaCardTransport,
    onEvent: (MediaCardEvent) -> Unit,
    wave: MediaLightWave?,
) {
    val source = remember { MediaLightWaveSource() }
    FilledIconButton(
        onClick = {
            wave?.startAt(source.centreInRoot)
            onEvent(MediaCardEvent.PlayPause)
        },
        enabled = transport.playPauseEnabled,
        modifier = Modifier.size(Sizes.MinTouchTarget).lightWaveSource(source),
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
    wave: MediaLightWave?,
    onClick: () -> Unit,
) {
    val source = remember { MediaLightWaveSource() }
    IconButton(
        onClick = {
            wave?.startAt(source.centreInRoot)
            onClick()
        },
        enabled = enabled,
        modifier = Modifier.size(Sizes.MinTouchTarget).lightWaveSource(source),
    ) {
        Icon(painter = painterResource(icon), contentDescription = label)
    }
}
