package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import kotlinx.coroutines.delay

internal data class ShownCover(val trackKey: String, val art: ImageBitmap?, val generation: Int)

@Stable
internal class HeldCover(trackKey: String, art: ImageBitmap?) {
    var shown: ShownCover by mutableStateOf(ShownCover(trackKey, art, generation = 0))
        private set

    suspend fun follow(trackKey: String, art: ImageBitmap?) {
        val waitsForArt = art == null && shown.art != null && trackKey != shown.trackKey
        if (waitsForArt) delay(COVER_WAIT_MS)
        shown = if (sameCover(shown.art, art)) {
            shown.copy(trackKey = trackKey)
        } else {
            ShownCover(trackKey, art, shown.generation + 1)
        }
    }
}

@Composable
internal fun rememberHeldCover(snapshot: TrackSnapshot): HeldCover {
    val held = remember { HeldCover(snapshot.key, snapshot.art) }
    LaunchedEffect(held, snapshot.key, snapshot.art) { held.follow(snapshot.key, snapshot.art) }
    return held
}

private fun sameCover(shown: ImageBitmap?, next: ImageBitmap?): Boolean = when {
    shown === next -> true
    shown == null || next == null -> false
    else -> shown.asAndroidBitmap().sameAs(next.asAndroidBitmap())
}

internal const val COVER_WAIT_MS = 600L
