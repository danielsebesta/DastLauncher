package dev.sebesta.dastlauncher.data.icons

import android.app.WallpaperColors
import android.app.WallpaperManager
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Hashes wallpaper accent inputs for finished-icon cache keys and invalidation. */
@Singleton
internal class WallpaperAccentStamp @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun current(): Int {
        val manager = context.getSystemService(WallpaperManager::class.java) ?: return 0
        val colors: WallpaperColors? = manager.getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
        return colors?.hashCode() ?: 0
    }
}
