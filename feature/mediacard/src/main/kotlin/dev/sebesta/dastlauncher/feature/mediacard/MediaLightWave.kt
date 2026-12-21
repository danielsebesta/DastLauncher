package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified

@Stable
internal class MediaLightWave {
    var originInRoot by mutableStateOf(Offset.Unspecified)
        private set
    var pulses by mutableIntStateOf(0)
        private set
    val progress = Animatable(1f)

    fun startAt(centreInRoot: Offset) {
        if (!centreInRoot.isSpecified) return
        originInRoot = centreInRoot
        pulses++
    }
}
