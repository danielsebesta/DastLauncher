package dev.sebesta.dastlauncher.theme

import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge

/**
 * Edge-to-edge bars whose icon appearance follows the launcher's resolved theme, not the system night mode, with a
 * fully transparent three-button navigation bar (settings / home system-bar fix).
 */
fun ComponentActivity.enableLauncherEdgeToEdge(darkTheme: Boolean) {
    val style = if (darkTheme) {
        SystemBarStyle.dark(Color.TRANSPARENT)
    } else {
        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
    }
    enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    window.isNavigationBarContrastEnforced = false
}
