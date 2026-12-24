package dev.sebesta.dastlauncher.home

import android.os.SystemClock
import android.view.MotionEvent
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

internal class LaunchTouchGuard(
    private val uptime: () -> Long = SystemClock::uptimeMillis,
) : DefaultLifecycleObserver {
    private var launchedAt: Long? = null
    private var isSwallowing = false

    fun onLaunched() {
        launchedAt = uptime()
    }

    override fun onResume(owner: LifecycleOwner) {
        launchedAt = null
    }

    fun swallows(action: Int): Boolean {
        if (action == MotionEvent.ACTION_DOWN) {
            isSwallowing = launchedAt?.let { uptime() - it < OPENING_MILLIS } == true
        }
        return isSwallowing
    }
}

internal const val OPENING_MILLIS = 600L
