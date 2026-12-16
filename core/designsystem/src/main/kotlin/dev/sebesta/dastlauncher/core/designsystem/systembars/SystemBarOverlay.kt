package dev.sebesta.dastlauncher.core.designsystem.systembars

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * What a popup or a sheet draws over each system bar's region: a translucent scrim, or an opaque surface where the
 * sheet itself reaches under the bar.
 */
@Immutable
data class SystemBarOverlay(val statusBar: Color, val navigationBar: Color) {
    companion object {
        /** The same [scrim] over both bars, as a centred popup draws it. */
        fun scrim(scrim: Color): SystemBarOverlay = SystemBarOverlay(statusBar = scrim, navigationBar = scrim)
    }
}
