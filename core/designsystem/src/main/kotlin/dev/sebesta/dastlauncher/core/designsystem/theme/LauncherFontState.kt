package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * The bundled family the launcher is drawn in (parity C7), published by the settings store once it has resolved the
 * stored choice. The platform choice is published too, so a reader that still needs a bundled face falls back to the
 * default instead of keeping the one it replaced.
 *
 * The type scale itself arrives through `DastLauncherTheme(font = ...)`. This exists for the one role the theme
 * cannot pass down: [glanceBoldClockTextStyle] asks for the heavy face outside the typography's own styles, and a
 * CompositionLocal is not an option here (the Compose ktlint rules forbid new ones). The settings store publishes
 * the family next to [CustomFontState] and for the same reason.
 */
object LauncherFontState {
    var font: LauncherFont by mutableStateOf(LauncherFont.Allo)
}
