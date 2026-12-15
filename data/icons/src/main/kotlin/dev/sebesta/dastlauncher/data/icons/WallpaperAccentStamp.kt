package dev.sebesta.dastlauncher.data.icons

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
        // OEM builds guard the wallpaper service; a refused read only costs the cache its accent key part.
        val colors = runCatching { manager.getWallpaperColors(WallpaperManager.FLAG_SYSTEM) }.getOrNull()
        return colors?.hashCode() ?: 0
    }
}
