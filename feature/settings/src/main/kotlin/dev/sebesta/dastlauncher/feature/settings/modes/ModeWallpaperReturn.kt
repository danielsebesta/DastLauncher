package dev.sebesta.dastlauncher.feature.settings.modes

import android.os.Build

internal object ModeWallpaperReturn {
    val isPossible: Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
}
