package dev.sebesta.dastlauncher.feature.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import dev.sebesta.dastlauncher.core.ui.modes.SolidModeSurface

@Composable
internal fun HomeModeSurface(color: Color?, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    if (color == null) Box(modifier, content = content) else SolidModeSurface(color, modifier, content)
}
