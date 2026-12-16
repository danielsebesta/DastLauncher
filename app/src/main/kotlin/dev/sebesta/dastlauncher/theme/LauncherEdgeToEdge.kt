package dev.sebesta.dastlauncher.theme

import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import dev.sebesta.dastlauncher.core.designsystem.systembars.SystemBarIcons

/**
 * Edge-to-edge bars whose icon appearance follows the launcher's resolved theme, not the system night mode, with a
 * fully transparent three-button navigation bar (settings / home system-bar fix). [icons], when given, then sets
 * each bar's icon tone for what is behind it, overriding the theme's.
 */
fun ComponentActivity.enableLauncherEdgeToEdge(darkTheme: Boolean, icons: SystemBarIcons? = null) {
    val style = if (darkTheme) {
        SystemBarStyle.dark(Color.TRANSPARENT)
    } else {
        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
    }
    enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    window.isNavigationBarContrastEnforced = false
    if (icons != null) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = icons.darkStatusBarIcons
        controller.isAppearanceLightNavigationBars = icons.darkNavigationBarIcons
    }
}
