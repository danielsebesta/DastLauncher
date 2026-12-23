package dev.sebesta.dastlauncher.feature.home.returning

import android.graphics.RectF
import android.view.SurfaceControl
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Rect
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.ui.launch.LandingSpot
import dev.sebesta.dastlauncher.core.ui.launch.LaunchIcons
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

internal class IconLanding(
    private val icons: LaunchIcons,
    private val contract: GestureNavContract,
    private val profileSerial: Long,
    private val finish: LandingFinish,
) {
    private val launched = icons.lastLaunched
    private var sent: LandingSpot? = null
    private var surface: SurfaceControl? = null

    init {
        finish.expect()
        answer()
    }

    suspend fun land(carrier: IconCarrier?): Any? {
        withTimeoutOrNull(FIND_ICON_MILLIS) { while (sent == null) nextFrame() }
        val landing = sent ?: return null
        withTimeoutOrNull(LANDING_MILLIS) {
            coroutineScope {
                val following = launch { while (true) nextFrame() }
                val riding = carrier?.let { launch { ride(it, landing) } }
                finish.await()
                following.cancel()
                riding?.cancel()
            }
        }
        return landing.target
    }

    private suspend fun ride(carrier: IconCarrier, landing: LandingSpot) = carrier.carry(landing) { control ->
        surface = control
        try {
            landing.isCovered = contract.answer(landing.bounds.toRectF(), finish.message(), control)
            finish.await()
        } finally {
            landing.isCovered = false
        }
    }

    private suspend fun nextFrame() {
        withFrameNanos {}
        answer()
    }

    private fun answer() {
        val spot = spot()?.takeIf { it.bounds != sent?.bounds } ?: return
        if (contract.answer(spot.bounds.toRectF(), finish.message(), surface)) sent = spot
    }

    private fun spot(): LandingSpot? {
        val component = contract.component
        fun sameApp(target: Any) = target is AppEntryId && target.packageName == component.packageName &&
            target.profileSerial == profileSerial
        return icons.landingSpot { it == launched && sameApp(it) }
            ?: icons.landingSpot { sameApp(it) && (it as AppEntryId).activityName == component.className }
            ?: icons.landingSpot(::sameApp)
    }
}

private fun Rect.toRectF() = RectF(left, top, right, bottom)

private const val FIND_ICON_MILLIS = 120L
private const val LANDING_MILLIS = 1_000L
