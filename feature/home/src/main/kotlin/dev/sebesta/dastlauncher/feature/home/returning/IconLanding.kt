package dev.sebesta.dastlauncher.feature.home.returning

import android.graphics.RectF
import android.os.Process
import android.view.SurfaceControl
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Rect
import dev.sebesta.dastlauncher.core.designsystem.motion.motionDurationScale
import dev.sebesta.dastlauncher.core.model.AppEntryId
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
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

internal class IconLanding(
    private val icons: LaunchIcons,
    home: LandingHome,
    private val contract: GestureNavContract,
    private val profileSerial: Long,
    private val finish: LandingFinish,
    time: TimeSource,
) {
    private val asked = time.markNow()
    private val launched = icons.lastLaunched
    private val places = setOf(home.layer.place)
    private var sent: LandingSpot? = null
    private var surface: SurfaceControl? = null

    init {
        finish.expect()
        if (home.layer.isKept) {
            (icons.originSpot().takeIf { closesTheLaunchedApp() } ?: spot())?.let(::answer)
        } else if (home.isAtRest) {
            spot()?.let(::answer)
        } else {
            home.rest()
        }
    }

    suspend fun land(carrier: IconCarrier?): Any? = coroutineScope {
        val landing = sent ?: return@coroutineScope null
        val riding = carrier?.let { launch { tryToRide(it, landing) } }
        withTimeoutOrNull(LANDING_TIME * coroutineContext.motionDurationScale().coerceAtLeast(1f).toDouble()) {
            val following = launch { while (true) follow(landing) }
            finish.await()
            following.cancel()
        }
        riding?.cancel()
        landing.target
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

    private suspend fun follow(landing: LandingSpot) {
        withFrameNanos {}
        icons.sameSpot(landing)?.takeIf { it.bounds != sent?.bounds }?.let(::answer)
    }

    private fun answer(spot: LandingSpot) {
        if (contract.answer(spot.bounds.toRectF(), finish.message(), surface)) sent = spot
    }

    private fun spot(): LandingSpot? {
        val component = contract.component
        fun sameApp(target: Any) = target is AppEntryId && target.packageName == component.packageName &&
            target.profileSerial == profileSerial
        val shortcut = (launched as? String)?.takeIf { closesTheLaunchedApp() }
        return shortcut?.let { icons.landingSpot(places) { target -> target == it } }
            ?: icons.landingSpot(places) { sameApp(it) && (it as AppEntryId).activityName == component.className }
            ?: icons.landingSpot(places) { it == launched && sameApp(it) }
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
private val LANDING_TIME = 1.seconds
