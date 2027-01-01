package dev.sebesta.dastlauncher.feature.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentWithReceiverOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import dev.sebesta.dastlauncher.core.ui.modes.SolidModeSurface

@Composable
internal fun HomeModeSurface(color: Color?, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val currentContent by rememberUpdatedState(content)
    val kept = remember { movableContentWithReceiverOf<BoxScope> { currentContent() } }
    if (color == null) {
        Box(modifier) { kept() }
    } else {
        SolidModeSurface(color, modifier) { kept() }
    }
}
