package dev.sebesta.dastlauncher.core.ui.launch

import androidx.compose.runtime.Stable
import androidx.compose.ui.geometry.Rect

@Stable
class LaunchIcons {
    private val placed = mutableListOf<PlacedIcon>()

    val echo = LaunchEcho()

    private var launch: Launch? = null

    internal fun add(icon: PlacedIcon) {
        placed += icon
    }

    internal fun remove(icon: PlacedIcon) {
        placed -= icon
    }

    fun boundsOf(target: Any?, near: Rect? = null): Rect? {
        if (target == null && near == null) return null
        return placed.asReversed().firstNotNullOfOrNull { icon ->
            icon.takeIf { target == null || it.target == target }
                ?.visibleScreenBounds()
                ?.takeIf { near == null || near.contains(it.center) }
        }
    }

    fun landingSpot(
        places: Set<IconPlace> = setOf(IconPlace.Home),
        matches: (Any) -> Boolean,
    ): LandingSpot? = placed
        .filter { it.landingPlace in places && matches(it.target) }
        .mapNotNull { icon -> icon.wholeScreenBounds()?.let { LandingSpot(icon, it) } }
        .maxByOrNull { it.bounds.area }

    fun onLaunched(target: Any?) {
        launch = Launch(target)
        echo.request(target, LaunchEcho.Kind.Launched)
    }

    val lastLaunched: Any?
        get() = launch?.target

    fun takeLaunch(): Launch? = launch.also { launch = null }

    fun forgetLaunch() {
        launch = null
    }

    class Launch(val target: Any?)
}
