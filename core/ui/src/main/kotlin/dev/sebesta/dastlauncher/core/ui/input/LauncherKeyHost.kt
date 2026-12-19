package dev.sebesta.dastlauncher.core.ui.input

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState

class LauncherKeyHost {
    private val handlers = mutableListOf<(LauncherKeyAction) -> Boolean>()

    fun register(handler: (LauncherKeyAction) -> Boolean): () -> Unit {
        handlers += handler
        return { handlers.remove(handler) }
    }

    fun dispatch(action: LauncherKeyAction): Boolean = handlers.asReversed().toList().any { it(action) }
}

interface LauncherKeyHostOwner {
    val keyHost: LauncherKeyHost
}

@Composable
fun currentLauncherKeyHost(): LauncherKeyHost? = (LocalActivity.current as? LauncherKeyHostOwner)?.keyHost

@Composable
fun LauncherKeyHandler(
    enabled: Boolean = true,
    host: LauncherKeyHost? = currentLauncherKeyHost(),
    handler: (LauncherKeyAction) -> Boolean,
) {
    val currentHandler by rememberUpdatedState(handler)
    DisposableEffect(host, enabled) {
        val unregister = if (enabled) host?.register { action -> currentHandler(action) } else null
        onDispose { unregister?.invoke() }
    }
}
