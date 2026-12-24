package dev.sebesta.dastlauncher.core.ui.launch

import androidx.compose.runtime.Stable
import androidx.compose.ui.geometry.Rect

@Stable
class LaunchIcons {
    internal val placed = mutableListOf<PlacedIcon>()

    val echo = LaunchEcho()

    private var launch: Launch? = null

    private var origin: PlacedIcon? = null

    internal fun add(icon: PlacedIcon) {
        placed += icon
    }

    internal fun remove(icon: PlacedIcon) {
        placed -= icon
        if (origin === icon) origin = null
    }

    fun boundsOf(target: Any?, near: Rect? = null): Rect? {
        origin = null
        if (target == null && near == null) return null
        return placed.asReversed().firstNotNullOfOrNull { icon ->
            icon.takeIf { target == null || it.target == target }
                ?.visibleScreenBounds()
                ?.takeIf { near == null || near.contains(it.center) }
                ?.also { origin = icon }
        }
    }

    fun originSpot(): LandingSpot? = origin?.takeIf { it.landingPlace != null }?.spot()

    fun sameSpot(spot: LandingSpot): LandingSpot? = placed.find(spot::isOn)?.spot()

    fun shows(place: IconPlace): Boolean = placed.any { it.landingPlace == place && it.wholeScreenBounds() != null }

    fun landingSpot(
        places: Set<IconPlace> = setOf(IconPlace.Home),
        matches: (Any) -> Boolean,
    ): LandingSpot? = placed
        .filter { it.landingPlace in places && matches(it.target) }
        .mapNotNull { it.spot() }
        .maxByOrNull { it.bounds.area }

    private fun PlacedIcon.spot(): LandingSpot? = wholeScreenBounds()?.let { LandingSpot(this, it) }

    fun onLaunched(target: Any?) {
        launch = Launch(target)
        if (origin?.target != target) origin = null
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
