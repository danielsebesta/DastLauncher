package dev.sebesta.dastlauncher.theme

import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import dev.sebesta.dastlauncher.core.designsystem.systembars.SystemBarIcons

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
