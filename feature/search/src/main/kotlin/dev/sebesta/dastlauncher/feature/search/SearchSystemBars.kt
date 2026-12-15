package dev.sebesta.dastlauncher.feature.search

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.luminance
import androidx.core.view.WindowCompat

/**
 * Status- and navigation-bar icons that follow the search surface rather than the wallpaper under it (polish audit
 * S1): dark icons on a light surface, light icons on a dark one. Home sets the bars for the wallpaper and does not
 * recompose when search covers it, so search sets them on every composition and puts home's back when it closes.
 */
@Composable
internal fun ApplySearchSystemBars() {
    val activity = LocalActivity.current as? Activity ?: return
    val lightSurface = MaterialTheme.colorScheme.surface.luminance() > LIGHT_LUMINANCE
    DisposableEffect(activity) {
        val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
        val statusBefore = controller.isAppearanceLightStatusBars
        val navigationBefore = controller.isAppearanceLightNavigationBars
        onDispose {
            controller.isAppearanceLightStatusBars = statusBefore
            controller.isAppearanceLightNavigationBars = navigationBefore
        }
    }
    SideEffect {
        val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
        controller.isAppearanceLightStatusBars = lightSurface
        controller.isAppearanceLightNavigationBars = lightSurface
    }
}

private const val LIGHT_LUMINANCE = 0.5f
