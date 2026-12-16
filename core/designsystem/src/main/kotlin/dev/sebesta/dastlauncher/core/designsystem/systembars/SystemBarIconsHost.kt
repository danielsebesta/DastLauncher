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
 * The one owner of the system-bar icon tone in a window. Screens say what is behind the bars with
 * [RequestSystemBarBackdrop]; a popup or a sheet over a screen adds what it draws over the bars with
 * [registerSystemBarOverlay]; the activity's theme applies [current]. Before this, the theme, home and search each
 * wrote the window's flags in their own effects, and whichever ran last won (night lane, bugs 3 and 4); and a popup's
 * scrim was not counted, so a light theme over a dark wallpaper put dark status icons on the dimmed grey under the
 * scrim, 2.1:1 on a device (second emulator pass, bug 5).
 */
@Stable
class SystemBarIconsHost {
    private val requests = mutableStateListOf<Request>()
    private val overlays = mutableStateListOf<Overlay>()

    /** The icons for what is behind the bars now, or null when no screen says. */
    val current: SystemBarIcons?
        get() = composited(skip = null)?.icons()

    /** The topmost screen's backdrop with every overlay of its layer over it, except [skip]. */
    internal fun composited(skip: Overlay?): SystemBarBackdrop? {
        val top = requests.lastOrNull { it.layer == SystemBarLayer.Overlay } ?: requests.lastOrNull() ?: return null
        return overlays
            .filter { it !== skip && it.layer == top.layer }
            .fold(top.backdrop) { backdrop, overlay -> backdrop.under(overlay.overlay) }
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

    internal class Overlay(val layer: SystemBarLayer, overlay: SystemBarOverlay) {
        var overlay by mutableStateOf(overlay)
    }
}

/** The window's [SystemBarIconsHost]; null where no activity theme applies one, such as a preview. */
val LocalSystemBarIconsHost = staticCompositionLocalOf<SystemBarIconsHost?> { null }

/** Tells the window what this screen draws behind the bars while it is composed; the request goes with it. */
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

/**
 * Tells the window what a popup or a sheet draws over the bars of the screen of [layer] while it is composed, and
 * returns the icons for the bars with it counted: a sheet in its own window applies them there, since that window
 * decides the bars while it is shown. Null without a host or a screen backdrop, where the theme decides.
 */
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
    SideEffect { registration.overlay = overlay }
    // Counted once whether or not the registration has landed yet, so the first frame already has the right tone.
    return host.composited(skip = registration)?.under(overlay)?.icons()
}
