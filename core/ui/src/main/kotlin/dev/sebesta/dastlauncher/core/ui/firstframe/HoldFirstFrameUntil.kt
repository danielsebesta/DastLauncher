package dev.sebesta.dastlauncher.core.ui.firstframe

import android.os.SystemClock
import android.view.View
import android.view.ViewTreeObserver

fun View.holdFirstFrameUntil(
    gate: FirstFrameGate,
    limitMs: Long,
    now: () -> Long = SystemClock::uptimeMillis,
) {
    val startedAt = now()
    viewTreeObserver.addOnPreDrawListener(
        object : ViewTreeObserver.OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                if (!gate.isOpen && now() - startedAt < limitMs) return false
                gate.open()
                viewTreeObserver.removeOnPreDrawListener(this)
                return true
            }
        },
    )
}
