package dev.sebesta.dastlauncher.home

import android.app.Activity
import android.os.Build
import dev.sebesta.dastlauncher.core.ui.firstframe.FirstFrameGate
import dev.sebesta.dastlauncher.core.ui.firstframe.holdFirstFrameUntil

private const val FIRST_FRAME_LIMIT_MS = 1_000L

internal fun Activity.drawFirstFrameOnlyWhenFinished(gate: FirstFrameGate) {
    window.decorView.holdFirstFrameUntil(gate, limitMs = FIRST_FRAME_LIMIT_MS)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        splashScreen.setOnExitAnimationListener { splash -> splash.remove() }
    }
}
