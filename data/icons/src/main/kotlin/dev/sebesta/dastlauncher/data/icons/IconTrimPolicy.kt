package dev.sebesta.dastlauncher.data.icons

import android.content.ComponentCallbacks2

internal object IconTrimPolicy {
    @Suppress("DEPRECATION")
    fun dropsFirstScreenIcons(level: Int): Boolean =
        level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL || level >= ComponentCallbacks2.TRIM_MEMORY_COMPLETE
}
