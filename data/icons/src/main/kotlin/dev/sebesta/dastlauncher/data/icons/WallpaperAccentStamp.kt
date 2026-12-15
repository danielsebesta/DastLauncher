package dev.sebesta.dastlauncher.data.icons

import android.app.WallpaperManager
import android.content.Context
import android.os.Handler
import android.os.Looper
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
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

    /**
     * The stamp again whenever the system wallpaper's colours change, so caches keyed on it can drop what was drawn
     * under the old wallpaper. A device whose wallpaper service refuses the listener gets a flow that simply never
     * emits — it must stay open, because a completed flow would take its collectors down with it.
     */
    fun changes(): Flow<Int> {
        val manager = context.getSystemService(WallpaperManager::class.java)
            ?: return callbackFlow { awaitClose { } }
        val handler = Handler(Looper.getMainLooper())
        return wallpaperAccentChanges(
            stamp = ::current,
            addListener = { listener ->
                runCatching { manager.addOnColorsChangedListener(listener, handler) }.isSuccess
            },
            removeListener = { listener ->
                runCatching { manager.removeOnColorsChangedListener(listener) }
            },
        )
    }
}

/**
 * The change feed behind [WallpaperAccentStamp.changes], with the wallpaper manager's two calls passed in so the
 * emission rules can be tested without a device. Emits the current [stamp] once on collection and again on every
 * system-wallpaper colour change; lock-screen wallpaper changes are ignored.
 */
internal fun wallpaperAccentChanges(
    stamp: () -> Int,
    addListener: (WallpaperManager.OnColorsChangedListener) -> Boolean,
    removeListener: (WallpaperManager.OnColorsChangedListener) -> Unit,
): Flow<Int> = callbackFlow {
    val listener = WallpaperManager.OnColorsChangedListener { _, which ->
        if (which and WallpaperManager.FLAG_SYSTEM != 0) trySend(stamp())
    }
    val registered = addListener(listener)
    trySend(stamp())
    awaitClose { if (registered) removeListener(listener) }
}
