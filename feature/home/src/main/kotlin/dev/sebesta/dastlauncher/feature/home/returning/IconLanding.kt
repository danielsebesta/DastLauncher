package dev.sebesta.dastlauncher.feature.home.returning

import android.graphics.RectF
import android.os.Process
import android.view.SurfaceControl
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Rect
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.ui.launch.IconPlace
import dev.sebesta.dastlauncher.core.ui.launch.LandingSpot
import dev.sebesta.dastlauncher.core.ui.launch.LaunchIcons
import dev.sebesta.dastlauncher.data.library.ProfileKind
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.library.ShortcutOwner
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

internal class IconLanding(
    private val icons: LaunchIcons,
    private val home: LandingHome,
    private val contract: GestureNavContract,
    private val profileSerial: Long,
    private val finish: LandingFinish,
) {
    private val asked = TimeSource.Monotonic.markNow()
    private val launched = icons.lastLaunched
    private var sent: LandingSpot? = null
    private var surface: SurfaceControl? = null
    private val staysInPlace = home.keepsPlace
    private val places = when {
        !staysInPlace -> setOf(IconPlace.Home)
        closesTheLaunchedApp() -> KEPT_PLACES
        else -> emptySet()
    }
    private var framesAtRest = if (isSettled()) FRAMES_TO_LAY_OUT else 0

    init {
        finish.expect()
        if (!isSettled()) home.rest()
        answer()
    }

    suspend fun land(carrier: IconCarrier?): Any? = coroutineScope {
        withTimeoutOrNull(FIND_ICON_MILLIS) { while (sent == null) nextFrame() }
        val riding = sent?.let { landing -> carrier?.let { launch { tryToRide(it, landing) } } }
        if (sent != null) {
            withTimeoutOrNull(LANDING_MILLIS) {
                val following = launch { while (true) nextFrame() }
                finish.await()
                following.cancel()
            }
        }
        riding?.cancel()
        sent?.target
    }

    private suspend fun tryToRide(carrier: IconCarrier, landing: LandingSpot) = try {
        ride(carrier, landing)
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: RuntimeException) {
        landing.isCovered = false
    }

    private suspend fun ride(carrier: IconCarrier, landing: LandingSpot) {
        carrier.carry(landing) { control ->
            if (asked.elapsedNow() > CARRY_DEADLINE) return@carry
            surface = control
            try {
                landing.isCovered = contract.answer(landing.bounds.toRectF(), finish.message(), control)
                finish.await()
            } finally {
                landing.isCovered = false
            }
        }
    }

    private suspend fun nextFrame() {
        withFrameNanos {}
        framesAtRest = if (isSettled()) framesAtRest + 1 else 0
        answer()
    }

    private fun isSettled() = staysInPlace || home.isAtRest

    private fun answer() {
        if (framesAtRest < FRAMES_TO_LAY_OUT) return
        val spot = spot()?.takeIf { it.bounds != sent?.bounds } ?: return
        if (contract.answer(spot.bounds.toRectF(), finish.message(), surface)) sent = spot
    }

    private fun spot(): LandingSpot? {
        val component = contract.component
        val shortcut = (launched as? String)?.takeIf { ShortcutKey.ownerOf(it)?.isClosing() == true }
        fun sameApp(target: Any) = target is AppEntryId && target.packageName == component.packageName &&
            target.profileSerial == profileSerial
        return icons.landingSpot(places) { it == launched && (it == shortcut || sameApp(it)) }
            ?: icons.landingSpot(places) { sameApp(it) && (it as AppEntryId).activityName == component.className }
            ?: icons.landingSpot(places, ::sameApp)
    }

    private fun closesTheLaunchedApp(): Boolean = when (launched) {
        is AppEntryId ->
            launched.packageName == contract.component.packageName && launched.profileSerial == profileSerial

        is String -> ShortcutKey.ownerOf(launched)?.isClosing() == true

        else -> false
    }

    private fun ShortcutOwner.isClosing(): Boolean {
        val personal = contract.user == Process.myUserHandle()
        return packageName == contract.component.packageName && (profile == ProfileKind.Personal) == personal
    }
}

private fun Rect.toRectF() = RectF(left, top, right, bottom)

private val CARRY_DEADLINE = 130.milliseconds
private val KEPT_PLACES = setOf(IconPlace.AppList, IconPlace.Folder)
private const val FRAMES_TO_LAY_OUT = 2
private const val FIND_ICON_MILLIS = 120L
private const val LANDING_MILLIS = 1_000L
