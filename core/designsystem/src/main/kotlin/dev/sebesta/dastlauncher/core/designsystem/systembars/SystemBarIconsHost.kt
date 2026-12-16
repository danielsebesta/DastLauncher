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

/**
 * The one owner of the system-bar icon tone in a window. Screens ask for icons with [RequestSystemBarIcons]; the
 * activity's theme applies [current]. Before this, the theme, home and search each wrote the window's flags in their
 * own effects, and whichever ran last won: home in a subcomposition overwrote search, and the theme overwrote home's
 * navigation bar, so a light theme over a dark wallpaper drew dark navigation icons (night lane, bugs 3 and 4).
 */
@Stable
class SystemBarIconsHost {
    private val requests = mutableStateListOf<Request>()

    /** The icons the topmost request asks for, or null when no screen asks. */
    val current: SystemBarIcons?
        get() = requests.lastOrNull { it.layer == SystemBarLayer.Overlay }?.icons ?: requests.lastOrNull()?.icons

    internal fun add(request: Request) {
        requests += request
    }

    internal fun remove(request: Request) {
        requests -= request
    }

    internal class Request(val layer: SystemBarLayer, icons: SystemBarIcons) {
        var icons by mutableStateOf(icons)
    }
}

/** The window's [SystemBarIconsHost]; null where no activity theme applies one, such as a preview. */
val LocalSystemBarIconsHost = staticCompositionLocalOf<SystemBarIconsHost?> { null }

/** Asks the window for [icons] while this is composed; the request goes away with it. */
@Composable
fun RequestSystemBarIcons(icons: SystemBarIcons, layer: SystemBarLayer = SystemBarLayer.Screen) {
    val host = LocalSystemBarIconsHost.current ?: return
    val request = remember(host, layer) { SystemBarIconsHost.Request(layer, icons) }
    DisposableEffect(request) {
        host.add(request)
        onDispose { host.remove(request) }
    }
    SideEffect { request.icons = icons }
}
