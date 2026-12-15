package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.File

/**
 * The font file the user picked in Settings > Appearance > Font (parity C8), published by the settings store
 * once it has resolved the stored choice to a file that exists.
 *
 * The theme reads it here because the app's theme call site takes only the appearance fields it already knew;
 * a null file means the bundled Allo or the system font applies.
 */
object CustomFontState {
    var file: File? by mutableStateOf(null)
}
