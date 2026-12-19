package dev.sebesta.dastlauncher.core.designsystem.systembars

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

@Stable
class SystemBarIconsHost {
    private val requests = mutableStateListOf<Request>()
    private val overlays = mutableStateListOf<Overlay>()

    val current: SystemBarIcons?
        get() = composited(skip = null)?.icons()

    internal fun composited(skip: Overlay?): SystemBarBackdrop? {
        val top = requests.lastOrNull { it.layer == SystemBarLayer.Overlay } ?: requests.lastOrNull() ?: return null
        return overlays
            .filter { it !== skip && it.layer == top.layer }
            .fold(top.backdrop) { backdrop, overlay -> backdrop.under(overlay.shown) }
    }

    internal fun add(request: Request) {
        requests += request
    }

    internal fun remove(request: Request) {
        requests -= request
    }

    internal fun add(overlay: Overlay) {
        overlays += overlay
    }

    internal fun remove(overlay: Overlay) {
        overlays -= overlay
    }

    internal class Request(val layer: SystemBarLayer, backdrop: SystemBarBackdrop) {
        var backdrop by mutableStateOf(backdrop)
    }

    internal class Overlay(val layer: SystemBarLayer, shown: SystemBarOverlay) {
        var shown by mutableStateOf(shown)
    }
}

val LocalSystemBarIconsHost = staticCompositionLocalOf<SystemBarIconsHost?> { null }

@Composable
fun RequestSystemBarBackdrop(backdrop: SystemBarBackdrop, layer: SystemBarLayer = SystemBarLayer.Screen) {
    val host = LocalSystemBarIconsHost.current ?: return
    val request = remember(host, layer) { SystemBarIconsHost.Request(layer, backdrop) }
    DisposableEffect(request) {
        host.add(request)
        onDispose { host.remove(request) }
    }
    SideEffect { request.backdrop = backdrop }
}

@Composable
fun registerSystemBarOverlay(
    overlay: SystemBarOverlay,
    layer: SystemBarLayer = SystemBarLayer.Screen,
): SystemBarIcons? {
    val host = LocalSystemBarIconsHost.current ?: return null
    val registration = remember(host, layer) { SystemBarIconsHost.Overlay(layer, overlay) }
    DisposableEffect(registration) {
        host.add(registration)
        onDispose { host.remove(registration) }
    }
    SideEffect { registration.shown = overlay }
    return host.composited(skip = registration)?.under(overlay)?.icons()
}
