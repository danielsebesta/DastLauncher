package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.center
import androidx.compose.ui.unit.toOffset

internal class MediaLightWaveSource {
    var centreInRoot: Offset = Offset.Unspecified
}

internal fun Modifier.lightWaveSource(source: MediaLightWaveSource): Modifier = onGloballyPositioned { coordinates ->
    source.centreInRoot = coordinates.positionInRoot() + coordinates.size.center.toOffset()
}
