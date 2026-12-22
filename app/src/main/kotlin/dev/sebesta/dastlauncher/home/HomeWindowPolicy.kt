package dev.sebesta.dastlauncher.home

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import dev.sebesta.dastlauncher.data.settings.HomeRotation
import dev.sebesta.dastlauncher.data.settings.HomeSettings

internal fun Activity.applyHomeWindowPolicy(home: HomeSettings) {
    requestedOrientation = when (home.rotation) {
        HomeRotation.FollowSystem -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        HomeRotation.PortraitOnly -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }
    val controller = WindowInsetsControllerCompat(window, window.decorView)
    if (home.hideStatusBar) {
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.statusBars())
    } else {
        controller.show(WindowInsetsCompat.Type.statusBars())
    }
}
