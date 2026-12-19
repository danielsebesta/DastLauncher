package dev.sebesta.dastlauncher.core.designsystem.systembars

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class SystemBarOverlay(val statusBar: Color, val navigationBar: Color) {
    companion object {
        fun scrim(scrim: Color): SystemBarOverlay = SystemBarOverlay(statusBar = scrim, navigationBar = scrim)
    }
}
