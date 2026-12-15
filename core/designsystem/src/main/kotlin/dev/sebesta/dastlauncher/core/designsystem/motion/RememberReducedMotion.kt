package dev.sebesta.dastlauncher.core.designsystem.motion

import android.content.ContentResolver
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

private val animationScaleNames = listOf(
    Settings.Global.ANIMATOR_DURATION_SCALE,
    Settings.Global.WINDOW_ANIMATION_SCALE,
    Settings.Global.TRANSITION_ANIMATION_SCALE,
)

/**
 * True while any of the system's three animation scales is below full speed. "Remove animations" sets them to
 * 0; a fractional scale (0.5 and friends) asks for calmer motion too, and our springs cannot scale, so the
 * snap-only scheme is the honest answer either way. Compose already shortens its own animations by the scale;
 * this tells our custom physics to do the same.
 */
@Composable
fun rememberReducedMotion(): Boolean {
    val resolver = LocalContext.current.contentResolver
    var reduced by remember(resolver) { mutableStateOf(resolver.animationsReduced()) }
    DisposableEffect(resolver) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                reduced = resolver.animationsReduced()
            }
        }
        animationScaleNames.forEach { name ->
            resolver.registerContentObserver(Settings.Global.getUriFor(name), false, observer)
        }
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return reduced
}

internal fun ContentResolver.animationsReduced(): Boolean = animationScaleNames.any { name ->
    Settings.Global.getFloat(this, name, 1f) < 1f
}
