package dev.sebesta.dastlauncher.feature.home.returning

import android.content.Context
import android.os.SystemClock
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.data.usage.ResumedApps
import javax.inject.Inject

internal class LaunchReturnPolicy(
    private val resumedApps: ResumedApps,
    private val elapsedClock: () -> Long,
    private val wallClock: () -> Long,
    private val recentsPackage: () -> String? = { null },
) {
    @Inject
    constructor(resumedApps: ResumedApps, @ApplicationContext context: Context) : this(
        resumedApps,
        SystemClock::elapsedRealtime,
        System::currentTimeMillis,
        context.resources::recentsPackage,
    )

    private var launch: Launch? = null

    var isAway = false
        private set

    var layer = ReturnLayer.Home
        private set

    val isReturning: Boolean
        get() = isAway || launch?.isFresh() == true

    fun onLaunched(app: LaunchedApp, from: ReturnLayer) {
        launch = Launch(app, from, elapsedClock(), wallClock())
    }

    fun onLeft(): Boolean {
        if (!isAway && launch?.isFresh() == false) launch = null
        isAway = true
        return launch?.layer?.isKept == true
    }

    fun onHomeIntent(closing: ClosingApp?, hasOwnIcon: (ClosingApp) -> Boolean): ReturnLayer {
        layer = if (isReturning) layerAfter(closing, hasOwnIcon) else ReturnLayer.Home
        launch = null
        isAway = false
        return layer
    }

    fun onResumed(): ReturnLayer {
        if (isAway) layer = layerAfter(closing = null) { false }
        launch = null
        isAway = false
        return layer
    }

    fun forget() {
        launch = null
        layer = ReturnLayer.Home
    }

    private fun layerAfter(closing: ClosingApp?, hasOwnIcon: (ClosingApp) -> Boolean): ReturnLayer {
        val launch = launch?.takeIf { it.layer.isKept } ?: return ReturnLayer.Home
        val isDirectReturn = closing?.let { launch.app.isClosing(it, hasOwnIcon) } ?: !otherAppCameLast(launch)
        return if (isDirectReturn) launch.layer else ReturnLayer.Home
    }

    private fun otherAppCameLast(launch: Launch): Boolean {
        val passing = PASSING_SYSTEM_SCREENS + setOfNotNull(recentsPackage())
        val last = resumedApps.resumedBetween(launch.atWallMillis, wallClock())?.lastOrNull { it !in passing }
        return last != null && last != launch.app.packageName
    }

    private fun Launch.isFresh(): Boolean = elapsedClock() - atElapsedMillis <= LEAVING_MILLIS

    private class Launch(
        val app: LaunchedApp,
        val layer: ReturnLayer,
        val atElapsedMillis: Long,
        val atWallMillis: Long,
    )
}

internal const val LEAVING_MILLIS: Long = 5_000L

internal val PASSING_SYSTEM_SCREENS: Set<String> = setOf(
    "android",
    "com.android.systemui",
    "com.android.permissioncontroller",
    "com.google.android.permissioncontroller",
    "com.android.intentresolver",
    "com.google.android.gms",
    "com.android.settings.intelligence",
)
