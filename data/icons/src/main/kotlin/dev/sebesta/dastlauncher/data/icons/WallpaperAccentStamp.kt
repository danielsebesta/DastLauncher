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

@Singleton
internal class WallpaperAccentStamp @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun current(): Int {
        val manager = context.getSystemService(WallpaperManager::class.java) ?: return 0
        val colors = runCatching { manager.getWallpaperColors(WallpaperManager.FLAG_SYSTEM) }.getOrNull()
        return colors?.hashCode() ?: 0
    }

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
