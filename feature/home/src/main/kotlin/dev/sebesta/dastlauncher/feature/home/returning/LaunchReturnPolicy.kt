package dev.sebesta.dastlauncher.feature.home.returning

import android.os.SystemClock
import dev.sebesta.dastlauncher.data.usage.ResumedApps
import javax.inject.Inject

internal class LaunchReturnPolicy(
    private val resumedApps: ResumedApps,
    private val elapsedClock: () -> Long,
    private val wallClock: () -> Long,
    private val windowMillis: Long = RETURN_WINDOW_MILLIS,
) {
    @Inject
    constructor(resumedApps: ResumedApps) : this(resumedApps, SystemClock::elapsedRealtime, System::currentTimeMillis)

    private var pending: PendingLaunch? = null

    val keepsPlaceWhileAway: Boolean
        @Synchronized
        get() = pending?.surface?.keepsPlace == true

    @Synchronized
    fun onLaunched(packageName: String?, surface: LaunchSurface) {
        pending = PendingLaunch(packageName, surface, elapsedClock(), wallClock())
    }

    @Synchronized
    fun onReturned(): ReturnDecision? {
        val launch = pending ?: return null
        pending = null
        return when {
            !launch.surface.keepsPlace -> ReturnDecision.Home
            elapsedClock() - launch.atElapsedMillis > windowMillis -> ReturnDecision.Home
            otherAppCameUp(launch) -> ReturnDecision.Home
            else -> ReturnDecision.KeepPlace
        }
    }

    @Synchronized
    fun onHomePressed(): ReturnDecision {
        pending = null
        return ReturnDecision.Home
    }

    @Synchronized
    fun onScreenOff(): ReturnDecision {
        pending = null
        return ReturnDecision.Home
    }

    private fun otherAppCameUp(launch: PendingLaunch): Boolean {
        val launched = launch.packageName ?: return false
        val resumed = resumedApps.resumedBetween(launch.atWallMillis, wallClock()) ?: return false
        return resumed.any { it != launched && it !in PASSING_SYSTEM_SCREENS }
    }

    private class PendingLaunch(
        val packageName: String?,
        val surface: LaunchSurface,
        val atElapsedMillis: Long,
        val atWallMillis: Long,
    )
}

internal const val RETURN_WINDOW_MILLIS: Long = 6_000L

internal val PASSING_SYSTEM_SCREENS: Set<String> = setOf(
    "android",
    "com.android.systemui",
    "com.android.permissioncontroller",
    "com.google.android.permissioncontroller",
    "com.android.intentresolver",
    "com.google.android.gms",
    "com.android.settings.intelligence",
)
